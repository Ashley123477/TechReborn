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

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.energy.IEnergyStorage;
import org.jspecify.annotations.Nullable;

public final class EnergyLookupCache {
	private final ServerLevel level;
	private final BlockPos pos;
	private final BlockCapabilityCache<EnergyStorage, @Nullable Direction> storages;
	private final BlockCapabilityCache<IEnergyStorage, @Nullable Direction> handlers;

	public EnergyLookupCache(ServerLevel level, BlockPos pos, @Nullable Direction side) {
		this.level = level;
		this.pos = pos.immutable();
		this.storages = BlockCapabilityCache.create(EnergyStorage.BLOCK, level, this.pos, side);
		this.handlers = BlockCapabilityCache.create(Capabilities.EnergyStorage.BLOCK, level, this.pos, side);
	}

	public @Nullable BlockEntity getBlockEntity() {
		return level.isLoaded(pos) ? level.getBlockEntity(pos) : null;
	}

	public @Nullable EnergyStorage find() {
		EnergyStorage storage = storages.getCapability();
		if (storage != null) {
			return storage;
		}
		IEnergyStorage handler = handlers.getCapability();
		return handler == null ? null : ForgeEnergy.fromHandler(handler);
	}
}
