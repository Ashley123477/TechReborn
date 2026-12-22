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
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import org.jspecify.annotations.Nullable;

public final class FluidMover {
	private FluidMover() {
	}

	public static int move(@Nullable IFluidHandler from, @Nullable IFluidHandler to, int maxAmount) {
		if (from == null || to == null) {
			return 0;
		}

		int moved = 0;
		for (int index = 0; index < from.getTanks() && moved < maxAmount; index++) {
			FluidStack content = from.getFluidInTank(index).copy();
			if (!content.isEmpty()) {
				moved += moveFluid(from, to, content.copyWithAmount(maxAmount - moved));
			}
		}
		return moved;
	}

	private static int moveFluid(IFluidHandler from, IFluidHandler to, FluidStack wanted) {
		FluidStack offered = from.drain(wanted.copy(), FluidAction.SIMULATE).copy();
		if (!isPartOf(offered, wanted)) {
			return 0;
		}

		int accepted = Math.min(to.fill(offered.copy(), FluidAction.SIMULATE), offered.getAmount());
		if (accepted <= 0) {
			return 0;
		}

		// buckets are all or nothing
		FluidStack request = offered.copyWithAmount(accepted);
		if (accepted < offered.getAmount() && from.drain(request.copy(), FluidAction.SIMULATE).getAmount() != accepted) {
			return 0;
		}

		FluidStack taken = from.drain(request.copy(), FluidAction.EXECUTE).copy();
		if (taken.isEmpty()) {
			return 0;
		}

		int filled = Math.clamp(to.fill(taken.copy(), FluidAction.EXECUTE), 0, taken.getAmount());
		if (filled < taken.getAmount()) {
			giveBack(from, to, taken.copyWithAmount(taken.getAmount() - filled));
		}
		return filled;
	}

	private static boolean isPartOf(FluidStack stack, FluidStack wanted) {
		return !stack.isEmpty() && stack.getAmount() <= wanted.getAmount() && FluidStack.isSameFluidSameComponents(stack, wanted);
	}

	private static void giveBack(IFluidHandler from, IFluidHandler to, FluidStack rest) {
		if (from instanceof TankHandler tank && tank.restore(rest)) {
			return;
		}
		rest.shrink(Math.clamp(from.fill(rest.copy(), FluidAction.EXECUTE), 0, rest.getAmount()));
		if (!rest.isEmpty() && to instanceof TankHandler tank) {
			tank.restore(rest);
		}
	}
}
