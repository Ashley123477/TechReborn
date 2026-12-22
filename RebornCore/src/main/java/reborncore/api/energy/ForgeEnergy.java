/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TeamReborn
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

package reborncore.api.energy;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jspecify.annotations.Nullable;
import reborncore.common.RebornCoreConfig;

import java.util.List;

// E <-> FE, whole units only
public final class ForgeEnergy {
	private static final int MAX_ATTEMPTS = 8;

	private ForgeEnergy() {
	}

	public static int rate() {
		return Math.max(1, RebornCoreConfig.forgeEnergyRate);
	}

	public static IEnergyStorage toHandler(EnergyStorage storage) {
		return new StorageHandler(storage);
	}

	public static EnergyStorage fromHandler(IEnergyStorage handler) {
		return handler instanceof StorageHandler(EnergyStorage storage) ? storage : new HandlerStorage(handler);
	}

	static @Nullable EnergyStorage fromItem(ItemStack stack) {
		if (stack.getCount() == 1) {
			IEnergyStorage handler = stack.getCapability(Capabilities.EnergyStorage.ITEM);
			return handler == null ? null : fromHandler(handler);
		}
		// most items treat a stack as a single item
		ItemStack single = stack.copyWithCount(1);
		IEnergyStorage handler = single.getCapability(Capabilities.EnergyStorage.ITEM);
		return handler == null ? null : fromHandler(new StackHandler(stack, single, handler));
	}

	public static long toForgeEnergy(long amount) {
		int rate = rate();
		return amount > Long.MAX_VALUE / rate ? Long.MAX_VALUE : amount * rate;
	}

	private static int toInt(long amount) {
		return (int) Math.min(amount, Integer.MAX_VALUE);
	}

	private record StorageHandler(EnergyStorage storage) implements IEnergyStorage {
		@Override
		public int receiveEnergy(int amount, boolean simulate) {
			int rate = rate();
			int offered = amount / rate;
			return offered <= 0 ? 0 : Math.toIntExact(storage.insert(offered, simulate) * rate);
		}

		@Override
		public int extractEnergy(int amount, boolean simulate) {
			int rate = rate();
			int wanted = amount / rate;
			return wanted <= 0 ? 0 : Math.toIntExact(storage.extract(wanted, simulate) * rate);
		}

		@Override
		public int getEnergyStored() {
			return toInt(toForgeEnergy(storage.getAmount()));
		}

		@Override
		public int getMaxEnergyStored() {
			return toInt(toForgeEnergy(storage.getCapacity()));
		}

		@Override
		public boolean canExtract() {
			return storage.supportsExtraction();
		}

		@Override
		public boolean canReceive() {
			return storage.supportsInsertion();
		}
	}

	public record HandlerStorage(IEnergyStorage handler) implements EnergyStorage {
		@Override
		public boolean supportsInsertion() {
			return handler.canReceive();
		}

		@Override
		public long insert(long maxAmount, boolean simulate) {
			checkSimulated(simulate);
			return simulate(handler::receiveEnergy, maxAmount);
		}

		@Override
		public boolean supportsExtraction() {
			return handler.canExtract();
		}

		@Override
		public long extract(long maxAmount, boolean simulate) {
			checkSimulated(simulate);
			return simulate(handler::extractEnergy, maxAmount);
		}

		public long push(long forgeEnergy) {
			int offered = toInt(forgeEnergy);
			return Math.clamp(handler.receiveEnergy(offered, false), 0, offered);
		}

		public long pull(long forgeEnergy) {
			int wanted = toInt(forgeEnergy);
			return Math.clamp(handler.extractEnergy(wanted, false), 0, wanted);
		}

		@Override
		public void addForgeEnergy(long forgeEnergy) {
			throw new UnsupportedOperationException("Transfers are settled on the side of this mod");
		}

		@Override
		public long getAmount() {
			return handler.getEnergyStored() / rate();
		}

		@Override
		public long getCapacity() {
			return handler.getMaxEnergyStored() / rate();
		}

		private static void checkSimulated(boolean simulate) {
			if (!simulate) {
				throw new UnsupportedOperationException("Use push or pull, or EnergyStorage.move");
			}
		}

		// can stop partway through a unit, so ask again
		private static long simulate(Operation operation, long maxAmount) {
			int rate = rate();
			int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE / rate) * rate;

			for (int attempt = 0; attempt < MAX_ATTEMPTS && amount > 0; attempt++) {
				int moved = operation.apply(amount, true);
				if (moved == amount) {
					return moved / rate;
				}
				if (moved > amount) {
					return 0;
				}
				amount = moved - moved % rate;
			}
			return 0;
		}

		private interface Operation {
			int apply(int amount, boolean simulate);
		}
	}

	private record StackHandler(ItemStack stack, ItemStack single, IEnergyStorage handler) implements IEnergyStorage {
		@Override
		public int receiveEnergy(int amount, boolean simulate) {
			int received = handler.receiveEnergy(amount / stack.getCount(), simulate) * stack.getCount();
			return apply(received, simulate);
		}

		@Override
		public int extractEnergy(int amount, boolean simulate) {
			int extracted = handler.extractEnergy(amount / stack.getCount(), simulate) * stack.getCount();
			return apply(extracted, simulate);
		}

		private int apply(int moved, boolean simulate) {
			if (!simulate && moved != 0) {
				for (DataComponentType<?> type : List.copyOf(stack.getComponents().keySet())) {
					if (!single.has(type)) {
						stack.remove(type);
					}
				}
				stack.applyComponents(single.getComponentsPatch());
			}
			return moved;
		}

		@Override
		public int getEnergyStored() {
			return toInt((long) handler.getEnergyStored() * stack.getCount());
		}

		@Override
		public int getMaxEnergyStored() {
			return toInt((long) handler.getMaxEnergyStored() * stack.getCount());
		}

		@Override
		public boolean canExtract() {
			return handler.canExtract();
		}

		@Override
		public boolean canReceive() {
			return handler.canReceive();
		}
	}
}
