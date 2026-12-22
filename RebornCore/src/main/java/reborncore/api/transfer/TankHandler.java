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

import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import reborncore.common.fluid.FluidValue;
import reborncore.common.util.Tank;

public record TankHandler(Tank tank) implements IFluidHandler {
	private static final long UNITS = FluidValue.UNITS_PER_MILLIBUCKET;

	private static int toInt(long units) {
		return (int) Math.min(units / UNITS, Integer.MAX_VALUE);
	}

	@Override
	public int getTanks() {
		return 1;
	}

	@Override
	public FluidStack getFluidInTank(int index) {
		return tank.getResource().toStack(toInt(tank.getAmount()));
	}

	@Override
	public int getTankCapacity(int index) {
		return toInt(tank.getCapacity());
	}

	@Override
	public boolean isFluidValid(int index, FluidStack stack) {
		return true;
	}

	@Override
	public int fill(FluidStack resource, FluidAction action) {
		if (resource.isEmpty()) {
			return 0;
		}
		int accepted = Math.min(resource.getAmount(), toInt(tank.getCapacity() - tank.getAmount()));
		return accepted <= 0 ? 0 : toInt(tank.insert(FluidVariant.of(resource), accepted * UNITS, action.simulate()));
	}

	@Override
	public FluidStack drain(FluidStack resource, FluidAction action) {
		if (resource.isEmpty()) {
			return FluidStack.EMPTY;
		}
		int available = Math.min(resource.getAmount(), toInt(tank.getAmount()));
		if (available <= 0) {
			return FluidStack.EMPTY;
		}
		return resource.copyWithAmount(toInt(tank.extract(FluidVariant.of(resource), available * UNITS, action.simulate())));
	}

	@Override
	public FluidStack drain(int maxDrain, FluidAction action) {
		FluidStack stored = getFluidInTank(0);
		return stored.isEmpty() || maxDrain <= 0 ? FluidStack.EMPTY : drain(stored.copyWithAmount(maxDrain), action);
	}

	boolean restore(FluidStack stack) {
		return tank.restore(FluidVariant.of(stack), stack.getAmount() * UNITS);
	}
}
