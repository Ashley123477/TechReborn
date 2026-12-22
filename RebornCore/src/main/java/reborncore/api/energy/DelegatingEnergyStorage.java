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

import org.jspecify.annotations.Nullable;

import java.util.function.BooleanSupplier;

public class DelegatingEnergyStorage implements EnergyStorage {
	protected final EnergyStorage backingStorage;
	protected final BooleanSupplier validPredicate;

	public DelegatingEnergyStorage(EnergyStorage backingStorage, @Nullable BooleanSupplier validPredicate) {
		this.backingStorage = backingStorage;
		this.validPredicate = validPredicate == null ? () -> true : validPredicate;
	}

	@Override
	public boolean supportsInsertion() {
		return validPredicate.getAsBoolean() && backingStorage.supportsInsertion();
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		return validPredicate.getAsBoolean() ? backingStorage.insert(maxAmount, simulate) : 0;
	}

	@Override
	public boolean supportsExtraction() {
		return validPredicate.getAsBoolean() && backingStorage.supportsExtraction();
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		return validPredicate.getAsBoolean() ? backingStorage.extract(maxAmount, simulate) : 0;
	}

	@Override
	public void addForgeEnergy(long forgeEnergy) {
		backingStorage.addForgeEnergy(forgeEnergy);
	}

	@Override
	public boolean canAddForgeEnergy() {
		return backingStorage.canAddForgeEnergy();
	}

	@Override
	public long getAmount() {
		return validPredicate.getAsBoolean() ? backingStorage.getAmount() : 0;
	}

	@Override
	public long getCapacity() {
		return validPredicate.getAsBoolean() ? backingStorage.getCapacity() : 0;
	}
}
