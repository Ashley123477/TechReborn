/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TechReborn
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

package techreborn.blockentity.generator.nuclear;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.Level;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;

import org.jspecify.annotations.Nullable;

import reborncore.api.energy.EnergyStorage;
import techreborn.init.TRBlockEntities;

public class ReactorChamberBlockEntity extends BlockEntity {

	@Nullable
	private BlockPos linkedReactorPos = null;

	/**
	 * Energy storage proxy that delegates to the linked reactor.
	 * This allows cables to extract energy from the reactor through the chamber.
	 */
	private final EnergyStorage energyProxy = new EnergyStorage() {
		@Override
		public long insert(long maxAmount, boolean simulate) {
			// Chambers don't accept energy input
			return 0;
		}

		@Override
		public long extract(long maxAmount, boolean simulate) {
			NuclearReactorBlockEntity reactor = getLinkedReactor();
			if (reactor == null) {
				return 0;
			}
			// Extract energy from the reactor's storage
			EnergyStorage reactorStorage = reactor.getSideEnergyStorage(null);
			if (reactorStorage != null) {
				return reactorStorage.extract(maxAmount, simulate);
			}
			return 0;
		}

		@Override
		public void addForgeEnergy(long forgeEnergy) {
			NuclearReactorBlockEntity reactor = getLinkedReactor();
			if (reactor != null) {
				reactor.getSideEnergyStorage(null).addForgeEnergy(forgeEnergy);
			}
		}

		@Override
		public long getAmount() {
			NuclearReactorBlockEntity reactor = getLinkedReactor();
			if (reactor == null) {
				return 0;
			}
			return reactor.getStored();
		}

		@Override
		public long getCapacity() {
			NuclearReactorBlockEntity reactor = getLinkedReactor();
			if (reactor == null) {
				return 0;
			}
			return reactor.getMaxStoredPower();
		}

		@Override
		public boolean supportsInsertion() {
			return false;
		}

		@Override
		public boolean supportsExtraction() {
			return getLinkedReactor() != null;
		}
	};

	public ReactorChamberBlockEntity(BlockPos pos, BlockState state) {
		super(TRBlockEntities.REACTOR_CHAMBER, pos, state);
	}

	/**
	 * Push energy from the reactor to adjacent to reactor blocks each tick.
	 */
	public static void tick(Level level, BlockPos pos, BlockState state, ReactorChamberBlockEntity chamber) {
		if (level.isClientSide()) {
			return;
		}

		if (chamber.getLinkedReactor() == null) {
			return;
		}

		for (Direction side : Direction.values()) {
			EnergyStorage source = chamber.getSideEnergyStorage(side);
			if (source == null) {
				continue;
			}

			EnergyStorage.move(
					source,
					EnergyStorage.find(level, pos.relative(side), side.getOpposite()),
					Long.MAX_VALUE
			);
		}
	}

	@Nullable
	public BlockPos getLinkedReactorPos() {
		return linkedReactorPos;
	}

	public void setLinkedReactorPos(@Nullable BlockPos pos) {
		this.linkedReactorPos = pos;
		setChanged();
		if (level != null) {
			invalidateCapabilities();
			level.updateNeighborsAt(worldPosition, getBlockState().getBlock());
		}
	}

	/**
	 * Get the linked reactor block entity, if it exists.
	 */
	@Nullable
	public NuclearReactorBlockEntity getLinkedReactor() {
		if (linkedReactorPos == null || level == null) {
			return null;
		}
		BlockEntity be = level.getBlockEntity(linkedReactorPos);
		if (be instanceof NuclearReactorBlockEntity reactor) {
			return reactor;
		}
		return null;
	}

	/**
	 * Get the energy storage for a specific side.
	 * Allows cables to connect.
	 */
	@Nullable
	public EnergyStorage getSideEnergyStorage(@Nullable Direction side) {
		// Only provide energy on sides not facing the reactor and only if it's linked to a reactor
		if (linkedReactorPos != null && getLinkedReactor() != null && side != null) {
			BlockPos sidePos = worldPosition.relative(side);
			if (sidePos.equals(linkedReactorPos)) {
				// Don't provide energy on the side facing the reactor
				return null;
			}
			return energyProxy;
		}
		return null;
	}

	@Override
	protected void saveAdditional(CompoundTag view, HolderLookup.Provider registries) {
		super.saveAdditional(view, registries);
		if (linkedReactorPos != null) {
			view.putInt("LinkedReactorX", linkedReactorPos.getX());
			view.putInt("LinkedReactorY", linkedReactorPos.getY());
			view.putInt("LinkedReactorZ", linkedReactorPos.getZ());
		}
	}

	@Override
	protected void loadAdditional(CompoundTag view, HolderLookup.Provider registries) {
		super.loadAdditional(view, registries);
		if (view.contains("LinkedReactorX")) {
			int x = view.getInt("LinkedReactorX");
			int y = view.getInt("LinkedReactorY");
			int z = view.getInt("LinkedReactorZ");
			linkedReactorPos = new BlockPos(x, y, z);
		} else {
			linkedReactorPos = null;
		}
	}
}
