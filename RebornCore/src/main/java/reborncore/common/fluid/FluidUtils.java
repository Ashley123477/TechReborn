/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2020 TeamReborn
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

package reborncore.common.fluid;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import reborncore.api.transfer.TankHandler;
import reborncore.common.fluid.container.FluidInstance;
import reborncore.common.util.Tank;

import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class FluidUtils {

	@NonNull
	public static Fluid fluidFromBlock(Block block) {
		if (block instanceof LiquidBlock fluidBlock) {
			return fluidBlock.fluid;
		}

		return Fluids.EMPTY;
	}

	public static List<Fluid> getAllFluids() {
		return BuiltInRegistries.FLUID.stream().collect(Collectors.toList());
	}

	public static boolean drainContainers(Tank tank, Container inventory, int inputSlot, int outputSlot) {
		return drainContainers(tank, inventory, inputSlot, outputSlot, false);
	}

	public static boolean drainContainers(Tank tank, Container inventory, int inputSlot, int outputSlot, boolean voidFluid) {
		IFluidHandlerItem container = getFluidHandler(inventory.getItem(inputSlot));
		if (container == null) {
			return false;
		}

		if (voidFluid) {
			boolean didSomething = false;
			for (int i = 0; i < container.getTanks(); i++) {
				FluidStack content = container.getFluidInTank(i).copy();
				if (content.isEmpty()) continue;

				didSomething |= !container.drain(content, FluidAction.EXECUTE).isEmpty();
			}
			return didSomething && exchangeContainer(inventory, inputSlot, outputSlot, container.getContainer());
		}

		TankHandler target = new TankHandler(tank);
		for (int i = 0; i < container.getTanks(); i++) {
			FluidStack content = container.getFluidInTank(i).copy();
			int accepted = content.isEmpty() ? 0 : target.fill(content, FluidAction.SIMULATE);
			if (accepted <= 0) continue;

			FluidStack drained = container.drain(content.copyWithAmount(accepted), FluidAction.EXECUTE).copy();
			if (drained.isEmpty()) continue;

			if (target.fill(drained, FluidAction.SIMULATE) == drained.getAmount()
				&& exchangeContainer(inventory, inputSlot, outputSlot, container.getContainer())) {
				target.fill(drained, FluidAction.EXECUTE);
				return true;
			}
			container.fill(drained, FluidAction.EXECUTE);
			return false;
		}
		return false;
	}

	public static boolean fillContainers(Tank source, Container inventory, int inputSlot, int outputSlot) {
		IFluidHandlerItem container = getFluidHandler(inventory.getItem(inputSlot));
		if (container == null) {
			return false;
		}

		TankHandler tank = new TankHandler(source);
		FluidStack offered = tank.drain(Integer.MAX_VALUE, FluidAction.SIMULATE);
		if (offered.isEmpty()) {
			return false;
		}

		int filled = container.fill(offered.copy(), FluidAction.EXECUTE);
		if (filled <= 0) {
			return false;
		}
		if (filled <= offered.getAmount() && exchangeContainer(inventory, inputSlot, outputSlot, container.getContainer())) {
			tank.drain(offered.copyWithAmount(filled), FluidAction.EXECUTE);
			return true;
		}
		container.drain(offered.copyWithAmount(filled), FluidAction.EXECUTE);
		return false;
	}

	private static boolean exchangeContainer(Container inventory, int inputSlot, int outputSlot, ItemStack result) {
		InvWrapper slots = new InvWrapper(inventory);
		if (!slots.insertItem(outputSlot, result.copy(), true).isEmpty()) {
			return false;
		}
		inventory.removeItem(inputSlot, 1);
		slots.insertItem(outputSlot, result.copy(), false);
		return true;
	}

	private static @Nullable IFluidHandlerItem getFluidHandler(ItemStack stack) {
		return stack.isEmpty() ? null : stack.copyWithCount(1).getCapability(Capabilities.FluidHandler.ITEM);
	}

	public static boolean fluidEquals(Fluid fluid, Fluid fluid1) {
		return fluid == fluid1;
	}

	public static boolean isContainer(ItemStack stack) {
		return getFluidHandler(stack) != null;
	}

	public static boolean isContainerEmpty(ItemStack stack) {
		IFluidHandler handler = getFluidHandler(stack);
		if (handler == null) return false;

		for (int i = 0; i < handler.getTanks(); i++) {
			if (!handler.getFluidInTank(i).isEmpty()) {
				return false;
			}
		}

		return true;
	}

	public static boolean containsMatchingFluid(ItemStack stack, Predicate<Fluid> predicate) {
		IFluidHandler handler = getFluidHandler(stack);
		if (handler == null) return false;

		for (int i = 0; i < handler.getTanks(); i++) {
			FluidStack content = handler.getFluidInTank(i);
			if (!content.isEmpty() && predicate.test(content.getFluid())) {
				return true;
			}
		}

		return false;
	}

	@Deprecated
	public static boolean interactWithFluidHandler(Player playerIn, Tank tank) {
		// TODO
		return false;
	}

	public static String getFluidName(FluidInstance fluidInstance) {
		return getFluidName(fluidInstance.fluid());
	}

	public static String getFluidName(Fluid fluid) {
		return Component.translatable(fluid.defaultFluidState().createLegacyBlock().getBlock().getDescriptionId()).getString();
	}
}
