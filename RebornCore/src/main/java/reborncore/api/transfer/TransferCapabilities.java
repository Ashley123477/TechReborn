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

package reborncore.api.transfer;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Container;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.energy.IEnergyStorage;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.SidedInvWrapper;
import org.jspecify.annotations.Nullable;
import reborncore.api.energy.EnergyStorage;
import reborncore.api.energy.ForgeEnergy;
import reborncore.api.energy.ItemEnergyStorage;
import reborncore.api.energy.SimpleEnergyItem;
import reborncore.common.BaseBlockEntityProvider;
import reborncore.common.blockentity.MachineBaseBlockEntity;
import reborncore.common.powerSystem.PowerAcceptorBlockEntity;
import reborncore.common.util.Tank;

import java.util.function.BiFunction;

public final class TransferCapabilities {
	private TransferCapabilities() {
	}

	public static void register(RegisterCapabilitiesEvent event) {
		for (Block block : BuiltInRegistries.BLOCK) {
			if (block instanceof BaseBlockEntityProvider) {
				registerEnergy(event, TransferCapabilities::getEnergy, block);
				event.registerBlock(Capabilities.FluidHandler.BLOCK, (level, pos, state, blockEntity, side) -> getFluids(blockEntity), block);
				event.registerBlock(Capabilities.ItemHandler.BLOCK, (level, pos, state, blockEntity, side) -> getItems(blockEntity, side), block);
			}
		}
		for (Item item : BuiltInRegistries.ITEM) {
			if (item instanceof SimpleEnergyItem) {
				event.registerItem(EnergyStorage.ITEM, (stack, context) -> ItemEnergyStorage.of(stack), item);
				event.registerItem(Capabilities.EnergyStorage.ITEM, (stack, context) -> toHandler(ItemEnergyStorage.of(stack)), item);
			}
		}
	}

	public static void registerEnergy(RegisterCapabilitiesEvent event, BiFunction<@Nullable BlockEntity, @Nullable Direction, @Nullable EnergyStorage> provider, Block... blocks) {
		event.registerBlock(EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> provider.apply(blockEntity, side), blocks);
		event.registerBlock(Capabilities.EnergyStorage.BLOCK, (level, pos, state, blockEntity, side) -> toHandler(provider.apply(blockEntity, side)), blocks);
	}

	private static @Nullable IEnergyStorage toHandler(@Nullable EnergyStorage storage) {
		return storage == null ? null : ForgeEnergy.toHandler(storage);
	}

	private static @Nullable EnergyStorage getEnergy(@Nullable BlockEntity blockEntity, @Nullable Direction side) {
		return blockEntity instanceof PowerAcceptorBlockEntity powerAcceptor ? powerAcceptor.getSideEnergyStorage(side) : null;
	}

	private static @Nullable IFluidHandler getFluids(@Nullable BlockEntity blockEntity) {
		if (blockEntity instanceof MachineBaseBlockEntity machine) {
			Tank tank = machine.getTank();
			return tank == null ? null : new TankHandler(tank);
		}
		return null;
	}

	private static @Nullable IItemHandler getItems(@Nullable BlockEntity blockEntity, @Nullable Direction side) {
		if (blockEntity instanceof ExposedItemsProvider provider) {
			return provider.getExposedItems(side);
		}
		return blockEntity instanceof Container container ? getContainerItems(container, side) : null;
	}

	public static IItemHandlerModifiable getContainerItems(Container container, @Nullable Direction side) {
		return container instanceof WorldlyContainer worldlyContainer && side != null
			? new SidedInvWrapper(worldlyContainer, side)
			: new InvWrapper(container);
	}
}
