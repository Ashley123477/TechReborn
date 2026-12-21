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

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.ItemCapability;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public interface EnergyStorage {
	BlockCapability<EnergyStorage, @Nullable Direction> BLOCK = BlockCapability.createSided(Identifier.fromNamespaceAndPath("reborncore", "energy"), EnergyStorage.class);
	ItemCapability<EnergyStorage, ItemAccess> ITEM = ItemCapability.create(Identifier.fromNamespaceAndPath("reborncore", "energy"), EnergyStorage.class, ItemAccess.class);

	DataComponentType<Long> ENERGY_COMPONENT = DataComponentType.<Long>builder()
		.persistent(Codec.LONG.validate(value -> value >= 0
			? DataResult.success(value)
			: DataResult.error(() -> "Energy can not be negative: " + value)))
		.networkSynchronized(ByteBufCodecs.VAR_LONG)
		.build();

	EnergyStorage EMPTY = new SimpleEnergyStorage(0, 0, 0);

	static @Nullable EnergyStorage find(Level level, BlockPos pos, @Nullable Direction side) {
		EnergyStorage storage = level.getCapability(BLOCK, pos, side);
		if (storage != null) {
			return storage;
		}
		EnergyHandler handler = level.getCapability(Capabilities.Energy.BLOCK, pos, side);
		return handler == null ? null : ForgeEnergy.fromHandler(handler);
	}

	static @Nullable EnergyStorage find(ItemAccess access) {
		if (access.getAmount() <= 0 || access.getResource().isEmpty()) {
			return null;
		}
		EnergyStorage storage = access.getCapability(ITEM);
		if (storage != null) {
			return storage;
		}
		EnergyHandler handler = access.getCapability(Capabilities.Energy.ITEM);
		return handler == null ? null : ForgeEnergy.fromHandler(handler);
	}

	static boolean isEnergyStorage(ItemStack stack) {
		return !stack.isEmpty() && find(ItemAccess.forStack(stack.copy())) != null;
	}

	static long move(@Nullable EnergyStorage from, @Nullable EnergyStorage to, long maxAmount, @Nullable TransactionContext transaction) {
		return EnergyMover.move(from, to, maxAmount, transaction);
	}

	default boolean supportsInsertion() {
		return true;
	}

	long insert(long maxAmount, TransactionContext transaction);

	default boolean supportsExtraction() {
		return true;
	}

	long extract(long maxAmount, TransactionContext transaction);

	long getAmount();

	long getCapacity();
}
