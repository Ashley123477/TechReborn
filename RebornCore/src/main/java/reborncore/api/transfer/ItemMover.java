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

import net.minecraft.core.BlockPos;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemHandlerHelper;
import net.neoforged.neoforge.items.wrapper.InvWrapper;
import net.neoforged.neoforge.items.wrapper.RangedWrapper;
import org.jspecify.annotations.Nullable;

public final class ItemMover {
	private ItemMover() {
	}

	public static int pull(@Nullable IItemHandler from, Container container, int slot, int maxAmount, Level level, BlockPos pos) {
		if (from == null) {
			return 0;
		}

		IItemHandler target = new RangedWrapper(new InvWrapper(container), slot, slot + 1);
		int moved = 0;
		for (int index = 0; index < from.getSlots() && moved < maxAmount; index++) {
			ItemStack taken = take(from, index, target, maxAmount - moved);
			if (taken.isEmpty()) {
				continue;
			}
			ItemStack rest = ItemHandlerHelper.insertItem(target, taken.copy(), false);
			moved += taken.getCount() - rest.getCount();
			if (!rest.isEmpty()) {
				rest = from.insertItem(index, rest.copy(), false);
				rest = ItemHandlerHelper.insertItem(from, rest.copy(), false);
				drop(level, pos, rest);
			}
		}
		return moved;
	}

	public static int push(Container container, int slot, @Nullable IItemHandler to, int maxAmount, Level level, BlockPos pos) {
		if (to == null) {
			return 0;
		}

		ItemStack taken = take(new InvWrapper(container), slot, to, maxAmount);
		if (taken.isEmpty()) {
			return 0;
		}
		ItemStack rest = ItemHandlerHelper.insertItem(to, taken.copy(), false).copy();
		rest.setCount(Math.min(rest.getCount(), taken.getCount()));
		if (rest.isEmpty()) {
			return taken.getCount();
		}

		int moved = taken.getCount() - rest.getCount();
		// slot might not accept items from outside
		ItemStack remaining = container.getItem(slot);
		if (remaining.isEmpty()) {
			container.setItem(slot, rest);
			container.setChanged();
		} else if (ItemStack.isSameItemSameComponents(remaining, rest)
			&& remaining.getCount() + rest.getCount() <= remaining.getMaxStackSize()) {
			container.setItem(slot, remaining.copyWithCount(remaining.getCount() + rest.getCount()));
			container.setChanged();
		} else {
			drop(level, pos, rest);
		}
		return moved;
	}

	private static ItemStack take(IItemHandler from, int slot, IItemHandler to, int maxAmount) {
		ItemStack offered = from.extractItem(slot, maxAmount, true).copy();
		if (offered.isEmpty()) {
			return ItemStack.EMPTY;
		}
		int accepted = offered.getCount() - ItemHandlerHelper.insertItem(to, offered.copy(), true).getCount();
		if (accepted <= 0) {
			return ItemStack.EMPTY;
		}
		if (accepted < offered.getCount() && from.extractItem(slot, accepted, true).getCount() != accepted) {
			return ItemStack.EMPTY;
		}
		return from.extractItem(slot, accepted, false).copy();
	}

	private static void drop(Level level, BlockPos pos, ItemStack stack) {
		if (!stack.isEmpty()) {
			Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
		}
	}
}
