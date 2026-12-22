/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2020 TechReborn
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package techreborn.blockentity.cable;

import reborncore.api.energy.ForgeEnergy;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import reborncore.api.energy.EnergyStorage;
import techreborn.init.TRContent;

import java.util.*;

class CableTickManager {
	private static final List<CableBlockEntity> cableList = new ArrayList<>();
	private static final List<OfferedEnergyStorage> targetStorages = new ArrayList<>();
	private static final Deque<CableBlockEntity> bfsQueue = new ArrayDeque<>();
	private static long tickCounter = 0;

	static {
		NeoForge.EVENT_BUS.addListener(ServerTickEvent.Pre.class, event -> tickCounter++);
	}

	static void handleCableTick(CableBlockEntity startingCable) {
		if (!(startingCable.getLevel() instanceof ServerLevel)) throw new IllegalStateException();

		try {
			gatherCables(startingCable);
			if (cableList.isEmpty()) return;

			// Group all energy into the network.
			long networkCapacity = 0;
			long networkAmount = 0;

			for (CableBlockEntity cable : cableList) {
				networkAmount += cable.energyContainer.amount;
				networkCapacity += cable.energyContainer.getCapacity();

				// Update cable connections.
				cable.appendTargets(targetStorages);
				// Block any cable I/O while we access the network amount directly.
				// Some things might try to access cables, for example a p2p tunnel pointing back at a cable.
				// If the cables and the network go out of sync, we risk duping or voiding energy.
				cable.ioBlocked = true;
			}

			// Just in case.
			if (networkAmount > networkCapacity) {
				networkAmount = networkCapacity;
			}

			// Pull energy from storages.
			networkAmount += dispatchTransfer(startingCable.getCableType(), TransferOperation.EXTRACT, networkCapacity - networkAmount);
			// Push energy into storages.
			networkAmount -= dispatchTransfer(startingCable.getCableType(), TransferOperation.INSERT, networkAmount);

			// Split energy evenly across cables.
			int cableCount = cableList.size();
			for (CableBlockEntity cable : cableList) {
				cable.energyContainer.amount = networkAmount / cableCount;
				networkAmount -= cable.energyContainer.amount;
				cableCount--;
				cable.setChanged();
				cable.ioBlocked = false;
			}
		} finally {
			cableList.clear();
			targetStorages.clear();
			bfsQueue.clear();
		}
	}

	private static boolean shouldTickCable(CableBlockEntity current) {
		// Make sure we only gather and tick each cable once per tick.
		if (current.lastTick == tickCounter) return false;
		// Make sure we ignore cables in non-ticking chunks.
		return current.getLevel() instanceof ServerLevel sw && sw.hasChunkAt(current.getBlockPos());
	}

	/**
	 * Perform a BFS to gather all connected ticking cables.
	 */
	private static void gatherCables(CableBlockEntity start) {
		if (!shouldTickCable(start)) return;

		bfsQueue.add(start);
		start.lastTick = tickCounter;
		cableList.add(start);

		while (!bfsQueue.isEmpty()) {
			CableBlockEntity current = bfsQueue.removeFirst();

			for (Direction direction : Direction.values()) {
				if (current.getAdjacentBlockEntity(direction) instanceof CableBlockEntity adjCable && current.getCableType().transferRate == adjCable.getCableType().transferRate) {
					if (shouldTickCable(adjCable)) {
						bfsQueue.add(adjCable);
						adjCable.lastTick = tickCounter;
						cableList.add(adjCable);
					}
				}
			}
		}
	}

	/**
	 * Perform a transfer operation across a list of targets.
	 */
	private static long dispatchTransfer(TRContent.Cables cableType, TransferOperation operation, long maxAmount) {
		// Build target list.
		List<SortableStorage> sortedTargets = new ArrayList<>();
		for (var storage : targetStorages) {
			sortedTargets.add(new SortableStorage(operation, storage));
		}
		// Shuffle for better average transfer.
		Collections.shuffle(sortedTargets);
		// Sort by lowest simulation target.
		sortedTargets.sort(Comparator.comparingLong(sortableStorage -> sortableStorage.simulationResult));
		// Actually perform the transfer.
		long transferredAmount = 0;
		for (int i = 0; i < sortedTargets.size(); ++i) {
			SortableStorage target = sortedTargets.get(i);
			int remainingTargets = sortedTargets.size() - i;
			long remainingAmount = maxAmount - transferredAmount;
			// Limit max amount to the cable transfer rate.
			long targetMaxAmount = Math.min(remainingAmount / remainingTargets, cableType.transferRate);

			long localTransferred = operation.transfer(target.storage, targetMaxAmount);
			if (localTransferred > 0) {
				transferredAmount += localTransferred;
				// Block duplicate operations.
				target.storage.afterTransfer();
			}
		}
		return transferredAmount;
	}

	private enum TransferOperation {
		EXTRACT {
			@Override
			long simulate(EnergyStorage storage, long maxAmount) {
				return storage.extract(maxAmount, true);
			}

			@Override
			long transfer(OfferedEnergyStorage target, long maxAmount) {
				if (!(target.storage() instanceof ForgeEnergy.HandlerStorage handler)) {
					return target.storage().extract(maxAmount, false);
				}
				// only count what we actually got
				long amount = handler.extract(maxAmount, true);
				return amount <= 0 ? 0 : target.convertForgeEnergy(handler.pull(ForgeEnergy.toForgeEnergy(amount)));
			}
		},
		INSERT {
			@Override
			long simulate(EnergyStorage storage, long maxAmount) {
				return storage.insert(maxAmount, true);
			}

			@Override
			long transfer(OfferedEnergyStorage target, long maxAmount) {
				if (!(target.storage() instanceof ForgeEnergy.HandlerStorage handler)) {
					return target.storage().insert(maxAmount, false);
				}
				long amount = handler.insert(maxAmount, true);
				if (amount <= 0) {
					return 0;
				}
				// put back what they didn't take
				long offered = ForgeEnergy.toForgeEnergy(amount);
				return amount - target.convertForgeEnergy(offered - handler.push(offered));
			}
		};

		abstract long simulate(EnergyStorage storage, long maxAmount);

		abstract long transfer(OfferedEnergyStorage target, long maxAmount);
	}

	private static class SortableStorage {
		private final OfferedEnergyStorage storage;
		private final long simulationResult;

		SortableStorage(TransferOperation operation, OfferedEnergyStorage storage) {
			this.storage = storage;
			this.simulationResult = operation.simulate(storage.storage(), Long.MAX_VALUE);
		}
	}
}
