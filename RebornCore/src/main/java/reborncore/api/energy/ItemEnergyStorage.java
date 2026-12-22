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

import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public final class ItemEnergyStorage implements EnergyStorage {
	private final ItemStack stack;
	private final long capacity;
	private final long maxInsert;
	private final long maxExtract;

	private ItemEnergyStorage(ItemStack stack, long capacity, long maxInsert, long maxExtract) {
		this.stack = stack;
		this.capacity = capacity;
		this.maxInsert = maxInsert;
		this.maxExtract = maxExtract;
	}

	public static @Nullable EnergyStorage of(ItemStack stack) {
		if (stack.getItem() instanceof SimpleEnergyItem energyItem) {
			return new ItemEnergyStorage(stack, energyItem.getEnergyCapacity(stack), energyItem.getEnergyMaxInput(stack), energyItem.getEnergyMaxOutput(stack));
		}
		return null;
	}

	private long storedPerItem() {
		return SimpleEnergyItem.getStoredEnergyUnchecked(stack);
	}

	@Override
	public boolean supportsInsertion() {
		return !stack.isEmpty() && maxInsert > 0;
	}

	@Override
	public long insert(long maxAmount, boolean simulate) {
		int count = stack.getCount();
		if (count == 0) {
			return 0;
		}
		long stored = storedPerItem();
		long perItem = Math.min(maxAmount / count, Math.min(maxInsert, capacity - stored));
		if (perItem <= 0) {
			return 0;
		}
		if (!simulate) {
			SimpleEnergyItem.setStoredEnergyUnchecked(stack, stored + perItem);
		}
		return perItem * count;
	}

	@Override
	public boolean supportsExtraction() {
		return !stack.isEmpty() && maxExtract > 0;
	}

	@Override
	public long extract(long maxAmount, boolean simulate) {
		int count = stack.getCount();
		if (count == 0) {
			return 0;
		}
		long stored = storedPerItem();
		long perItem = Math.min(maxAmount / count, Math.min(maxExtract, stored));
		if (perItem <= 0) {
			return 0;
		}
		if (!simulate) {
			SimpleEnergyItem.setStoredEnergyUnchecked(stack, stored - perItem);
		}
		return perItem * count;
	}

	@Override
	public boolean canAddForgeEnergy() {
		// can't split the rest between the items
		return stack.getCount() == 1;
	}

	@Override
	public void addForgeEnergy(long forgeEnergy) {
		int count = stack.getCount();
		if (count != 1) {
			throw new IllegalStateException("Can not settle a transfer with a stack of " + count);
		}
		int rate = ForgeEnergy.rate();
		long total = stack.getOrDefault(REMAINDER_COMPONENT, 0) + forgeEnergy;
		SimpleEnergyItem.setStoredEnergyUnchecked(stack, storedPerItem() + total / rate);

		int remainder = (int) (total % rate);
		if (remainder > 0) {
			stack.set(REMAINDER_COMPONENT, remainder);
		} else {
			stack.remove(REMAINDER_COMPONENT);
		}
	}

	@Override
	public long getAmount() {
		return stack.getCount() * storedPerItem();
	}

	@Override
	public long getCapacity() {
		return stack.getCount() * capacity;
	}
}
