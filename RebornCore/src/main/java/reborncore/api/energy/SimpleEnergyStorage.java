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

public class SimpleEnergyStorage implements EnergyStorage {
	public final long capacity;
	public final long maxInsert;
	public final long maxExtract;
	public long amount = 0;
	public int remainder = 0;

	public SimpleEnergyStorage(long capacity, long maxInsert, long maxExtract) {
		if (capacity < 0 || maxInsert < 0 || maxExtract < 0) {
			throw new IllegalArgumentException("Capacity and limits can not be negative");
		}
		this.capacity = capacity;
		this.maxInsert = maxInsert;
		this.maxExtract = maxExtract;
	}

	@Override
	public boolean supportsInsertion() {
		return maxInsert > 0;
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		long inserted = Math.min(maxInsert, Math.min(maxAmount, capacity - amount));
		if (inserted <= 0) {
			return 0;
		}
		if (!simulate) {
			amount += inserted;
			onChanged();
		}
		return inserted;
	}

	@Override
	public boolean supportsExtraction() {
		return maxExtract > 0;
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		long extracted = Math.min(maxExtract, Math.min(maxAmount, amount));
		if (extracted <= 0) {
			return 0;
		}
		if (!simulate) {
			amount -= extracted;
			onChanged();
		}
		return extracted;
	}

	@Override
	public void addForgeEnergy(long forgeEnergy) {
		int rate = ForgeEnergy.rate();
		long total = remainder + forgeEnergy;
		amount += total / rate;
		remainder = (int) (total % rate);
		onChanged();
	}

	@Override
	public long getAmount() {
		return amount;
	}

	@Override
	public long getCapacity() {
		return capacity;
	}

	protected void onChanged() {
	}
}
