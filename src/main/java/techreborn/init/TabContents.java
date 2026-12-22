/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2020 TechReborn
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

package techreborn.init;

import java.util.Collection;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Consumer;

public final class TabContents {
	private final CreativeModeTab.ItemDisplayParameters context;
	private final List<ItemStack> displayStacks;
	private final List<ItemStack> searchStacks;

	private TabContents(BuildCreativeModeTabContentsEvent event) {
		this.context = event.getParameters();
		this.displayStacks = new ArrayList<>(event.getParentEntries());
		this.searchStacks = new ArrayList<>(event.getSearchEntries());
	}

	public static void modify(BuildCreativeModeTabContentsEvent event, ResourceKey<CreativeModeTab> tab, Consumer<TabContents> modifier) {
		if (!event.getTabKey().equals(tab)) {
			return;
		}
		TabContents contents = new TabContents(event);
		modifier.accept(contents);
		replace(event, contents.displayStacks, TabVisibility.PARENT_TAB_ONLY);
		replace(event, contents.searchStacks, TabVisibility.SEARCH_TAB_ONLY);
	}

	private static void replace(BuildCreativeModeTabContentsEvent event, List<ItemStack> stacks, TabVisibility visibility) {
		Collection<ItemStack> entries = visibility == TabVisibility.PARENT_TAB_ONLY ? event.getParentEntries() : event.getSearchEntries();
		List.copyOf(entries).forEach(stack -> event.remove(stack, visibility));
		List<ItemStack> added = new ArrayList<>();
		for (ItemStack stack : stacks) {
			if (added.stream().noneMatch(other -> ItemStack.isSameItemSameComponents(other, stack))) {
				added.add(stack);
				event.accept(stack, visibility);
			}
		}
	}

	public CreativeModeTab.ItemDisplayParameters getContext() {
		return context;
	}

	public boolean shouldShowOpRestrictedItems() {
		return context.hasPermissions();
	}

	public void accept(ItemLike item) {
		accept(new ItemStack(item));
	}

	public void accept(ItemStack stack) {
		insert(displayStacks, displayStacks.size(), List.of(stack));
		insert(searchStacks, searchStacks.size(), List.of(stack));
	}

	public void insertAfter(ItemLike existing, ItemLike... items) {
		List<ItemStack> stacks = Arrays.stream(items).map(ItemStack::new).toList();
		insertAfter(displayStacks, existing, stacks);
		insertAfter(searchStacks, existing, stacks);
	}

	public void insertBefore(ItemLike existing, ItemLike... items) {
		insertBefore(existing, Arrays.stream(items).map(ItemStack::new).toArray(ItemStack[]::new));
	}

	public void insertBefore(ItemLike existing, ItemStack... stacks) {
		insertBefore(displayStacks, existing, List.of(stacks));
		insertBefore(searchStacks, existing, List.of(stacks));
	}

	private void insertAfter(List<ItemStack> contents, ItemLike existing, List<ItemStack> stacks) {
		for (int i = contents.size() - 1; i >= 0; i--) {
			if (contents.get(i).is(existing.asItem())) {
				insert(contents, i + 1, stacks);
				return;
			}
		}
		insert(contents, contents.size(), stacks);
	}

	private void insertBefore(List<ItemStack> contents, ItemLike existing, List<ItemStack> stacks) {
		for (int i = 0; i < contents.size(); i++) {
			if (contents.get(i).is(existing.asItem())) {
				insert(contents, i, stacks);
				return;
			}
		}
		insert(contents, contents.size(), stacks);
	}

	private void insert(List<ItemStack> contents, int index, List<ItemStack> stacks) {
		contents.addAll(index, stacks.stream().filter(stack -> stack.isItemEnabled(context.enabledFeatures())).toList());
	}
}
