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

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public final class ItemEnergyStorage implements EnergyStorage {
	private final ItemAccess access;
	private final Item item;
	private final long capacity;
	private final long maxInsert;
	private final long maxExtract;

	private ItemEnergyStorage(ItemAccess access, Item item, long capacity, long maxInsert, long maxExtract) {
		this.access = access;
		this.item = item;
		this.capacity = capacity;
		this.maxInsert = maxInsert;
		this.maxExtract = maxExtract;
	}

	public static @Nullable EnergyStorage of(ItemStack stack, ItemAccess access) {
		if (stack.getItem() instanceof SimpleEnergyItem energyItem) {
			return new ItemEnergyStorage(access, stack.getItem(), energyItem.getEnergyCapacity(stack), energyItem.getEnergyMaxInput(stack), energyItem.getEnergyMaxOutput(stack));
		}
		return null;
	}

	private int count() {
		return access.getResource().is(item) ? access.getAmount() : 0;
	}

	private long storedPerItem() {
		return SimpleEnergyItem.getStoredEnergyUnchecked(access.getResource().toStack());
	}

	private boolean setPerItem(long energy, int count, TransactionContext transaction) {
		ItemStack stack = access.getResource().toStack();
		SimpleEnergyItem.setStoredEnergyUnchecked(stack, energy);
		ItemResource charged = ItemResource.of(stack);

		try (Transaction nested = Transaction.open(transaction)) {
			if (access.extract(access.getResource(), count, nested) == count && access.insert(charged, count, nested) == count) {
				nested.commit();
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean supportsInsertion() {
		return count() > 0 && maxInsert > 0;
	}

	@Override
	public long insert(long maxAmount, TransactionContext transaction) {
		int count = count();
		if (count == 0) {
			return 0;
		}
		long stored = storedPerItem();
		long perItem = Math.min(maxAmount / count, Math.min(maxInsert, capacity - stored));
		return perItem > 0 && setPerItem(stored + perItem, count, transaction) ? perItem * count : 0;
	}

	@Override
	public boolean supportsExtraction() {
		return count() > 0 && maxExtract > 0;
	}

	@Override
	public long extract(long maxAmount, TransactionContext transaction) {
		int count = count();
		if (count == 0) {
			return 0;
		}
		long stored = storedPerItem();
		long perItem = Math.min(maxAmount / count, Math.min(maxExtract, stored));
		return perItem > 0 && setPerItem(stored - perItem, count, transaction) ? perItem * count : 0;
	}

	@Override
	public long getAmount() {
		int count = count();
		return count == 0 ? 0 : count * storedPerItem();
	}

	@Override
	public long getCapacity() {
		return count() * capacity;
	}
}
