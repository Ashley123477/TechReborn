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

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.TransferPreconditions;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import reborncore.common.fluid.FluidValue;
import reborncore.common.util.Tank;

import java.util.Objects;

public record TankHandler(Tank tank) implements ResourceHandler<FluidResource> {
	private static final long UNITS = FluidValue.UNITS_PER_MILLIBUCKET;

	@Override
	public int size() {
		return 1;
	}

	@Override
	public FluidResource getResource(int index) {
		Objects.checkIndex(index, 1);
		return tank.getResource().toResource();
	}

	@Override
	public long getAmountAsLong(int index) {
		Objects.checkIndex(index, 1);
		return tank.getAmount() / UNITS;
	}

	@Override
	public long getCapacityAsLong(int index, FluidResource resource) {
		Objects.checkIndex(index, 1);
		return tank.getCapacity() / UNITS;
	}

	@Override
	public boolean isValid(int index, FluidResource resource) {
		Objects.checkIndex(index, 1);
		return true;
	}

	@Override
	public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
		Objects.checkIndex(index, 1);
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		long accepted = Math.min(amount, (tank.getCapacity() - tank.getAmount()) / UNITS);
		return accepted <= 0 ? 0 : (int) (tank.insert(FluidVariant.of(resource), accepted * UNITS, transaction) / UNITS);
	}

	@Override
	public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
		Objects.checkIndex(index, 1);
		TransferPreconditions.checkNonEmptyNonNegative(resource, amount);
		long available = Math.min(amount, tank.getAmount() / UNITS);
		return available <= 0 ? 0 : (int) (tank.extract(FluidVariant.of(resource), available * UNITS, transaction) / UNITS);
	}
}
