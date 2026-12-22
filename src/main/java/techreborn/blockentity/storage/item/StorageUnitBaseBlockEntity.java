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

package techreborn.blockentity.storage.item;

import reborncore.common.util.NbtHelper;
import net.neoforged.neoforge.items.wrapper.CombinedInvWrapper;
import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.items.IItemHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Tuple;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PlayerHeadItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.HolderLookup;
import org.jspecify.annotations.Nullable;
import reborncore.api.IListInfoProvider;
import reborncore.api.IToolDrop;
import reborncore.api.blockentity.InventoryProvider;
import reborncore.api.transfer.ExposedItemsProvider;
import reborncore.api.transfer.TransferCapabilities;
import reborncore.common.blockentity.MachineBaseBlockEntity;
import reborncore.common.screen.BuiltScreenHandler;
import reborncore.common.screen.BuiltScreenHandlerProvider;
import reborncore.common.screen.builder.ScreenHandlerBuilder;
import reborncore.common.util.ItemUtils;
import reborncore.common.util.RebornInventory;
import reborncore.common.util.WorldUtils;
import techreborn.init.TRBlockEntities;
import techreborn.init.TRContent;

import java.util.List;


public class StorageUnitBaseBlockEntity extends MachineBaseBlockEntity implements ExposedItemsProvider, InventoryProvider, IToolDrop, IListInfoProvider, BuiltScreenHandlerProvider {

	// Inventory constants
	public static final int INPUT_SLOT = 0;
	public static final int OUTPUT_SLOT = 1;

	// Client sync variables for GUI, what and how much stored
	public int storedAmount = 0;

	protected final RebornInventory<StorageUnitBaseBlockEntity> inventory;
	private int maxCapacity;
	private int serverCapacity = -1;

	private ItemStack storeItemStack;

	private TRContent.StorageUnit type;

	// A locked storage unit will continue behaving as if it contains
	// the locked-in item, even if the stored amount drops to zero.
	private ItemStack lockedItemStack = ItemStack.EMPTY;

	public StorageUnitBaseBlockEntity(BlockPos pos, BlockState state) {
		super(TRBlockEntities.STORAGE_UNIT, pos, state);
		inventory = new RebornInventory<>(2, "ItemInventory", 64, this);
	}

	public StorageUnitBaseBlockEntity(BlockPos pos, BlockState state, TRContent.StorageUnit type) {
		super(TRBlockEntities.STORAGE_UNIT, pos, state);
		inventory = new RebornInventory<>(2, "ItemInventory", 64, this);
		configureEntity(type);
	}
	private void configureEntity(TRContent.StorageUnit type) {
		// Set capacity to local config unless overridden by server
		if(serverCapacity == -1){
			this.maxCapacity = type.capacity;
		}
		storeItemStack = ItemStack.EMPTY;
		this.type = type;
	}

	public boolean isLocked() {
		return lockedItemStack != ItemStack.EMPTY;
	}

	public void setLocked(boolean value) {
		if (isLocked() == value) {
			return;
		}

		// Only set lockedItem in response to user input
		ItemStack stack = getStoredStack().copy();
		stack.setCount(1);
		lockedItemStack = value ? stack : ItemStack.EMPTY;
		syncWithAll();
	}

	public boolean canModifyLocking() {
		// Can always be unlocked
		if (isLocked()) {
			return true;
		}

		// Can only lock if there is an item to lock
		return !isEmpty();
	}

	private void populateOutput() {
		// Set to storeItemStack to get the stack type
		ItemStack output = storeItemStack.copy();

		int outputSlotCount = inventory.getItem(OUTPUT_SLOT).getCount();

		// Set to current outputSlot count
		output.setCount(outputSlotCount);

		// Calculate amount needed to fill stack in output slot
		int amountToFill = getStoredStack().getMaxStackSize() - outputSlotCount;

		if (storeItemStack.getCount() >= amountToFill) {
			storeItemStack.shrink(amountToFill);

			if (storeItemStack.isEmpty()) {
				storeItemStack = ItemStack.EMPTY;
			}

			output.grow(amountToFill);
		} else {
			output.grow(storeItemStack.getCount());
			storeItemStack = ItemStack.EMPTY;
		}

		inventory.setItem(OUTPUT_SLOT, output);
	}

	private void addStoredItemCount(int amount) {
		storeItemStack.grow(amount);
	}

	public ItemStack getStoredStack() {
		return storeItemStack.isEmpty() ? inventory.getItem(OUTPUT_SLOT) : storeItemStack;
	}

	// Returns the ItemStack to be displayed to the player via UI / model
	public ItemStack getDisplayedStack() {
		if (!isLocked()) {
			return getStoredStack();
		} else {
			// Render the locked stack even if the unit is empty
			return lockedItemStack;
		}
	}

	public ItemStack getAll() {
		ItemStack returnStack = ItemStack.EMPTY;

		if (!isEmpty()) {
			returnStack = getStoredStack().copy();
			returnStack.setCount(getCurrentCapacity());
		}

		return returnStack;
	}

	public ItemStack processInput(ItemStack inputStack) {
		if (!canPlaceItem(INPUT_SLOT, inputStack)){
			return inputStack;
		}

		// Amount of items that can be added before reaching capacity
		int reminder = maxCapacity - getCurrentCapacity();
		NonNullList<ItemStack> optionalShulkerStack = ItemUtils.getBlockEntityStacks(inputStack);
		if (isLocked() && ItemUtils.canExtractFromCachedShulker(optionalShulkerStack, lockedItemStack) > 0 ) {
			Tuple<Integer, ItemStack> pair = ItemUtils.extractFromShulker(inputStack, optionalShulkerStack, lockedItemStack, reminder);
			if (pair.getA() != 0) {
				int amount = pair.getA();
				if (storeItemStack.isEmpty()) {
					storeItemStack = lockedItemStack.copy();
					amount = amount -1;
				}
				addStoredItemCount(amount);
				inputStack = pair.getB().copy();
				inventory.setHasChanged();
			}
			return inputStack;
		}
		if (inputStack.getCount() <= reminder) {
			// Add full stack
			if (storeItemStack == ItemStack.EMPTY){
				// copy input stack into stored if everything is in OUTPUT_SLOT
				storeItemStack = inputStack.copy();
			}
			else {
				addStoredItemCount(inputStack.getCount());
			}

			inputStack = ItemStack.EMPTY;
		} else {
			// Add only what is needed to reach max capacity
			if (storeItemStack == ItemStack.EMPTY) {
				storeItemStack = inputStack.copy();
				storeItemStack.setCount(reminder);
			} else {
				addStoredItemCount(reminder);
			}
			inputStack.shrink(reminder);
		}

		inventory.setHasChanged();
		return inputStack;
	}

	// Creative function
	private void fillToCapacity() {
		storeItemStack = getStoredStack();
		storeItemStack.setCount(maxCapacity);

		inventory.setItem(OUTPUT_SLOT, ItemStack.EMPTY);
	}

	public boolean isFull() {
		return getCurrentCapacity() == maxCapacity;
	}

	public int getCurrentCapacity() {
		return storeItemStack.getCount() + inventory.getItem(OUTPUT_SLOT).getCount();
	}

	// MachineBaseBlockEntity
	@Override
	public void tick(Level level, BlockPos pos, BlockState state, MachineBaseBlockEntity blockEntity) {
		super.tick(level, pos, state, blockEntity);
		if (!(level instanceof ServerLevel)) {
			return;
		}
		// If there is an item in the input AND stored is less than max capacity
		if (!inventory.getItem(INPUT_SLOT).isEmpty() && !isFull()) {
			inventory.setItem(INPUT_SLOT, processInput(inventory.getItem(INPUT_SLOT)));
		}

		// Fill output slot with goodies when stored has items and output count is less than max stack size
		if (storeItemStack.getCount() > 0 && inventory.getItem(OUTPUT_SLOT).getCount() < getStoredStack().getMaxStackSize()) {
			populateOutput();
		}

		if (type == TRContent.StorageUnit.CREATIVE) {
			if (!isFull() && !isEmpty()) {
				fillToCapacity();
			}
			// void input items for creative storage (#2205)
			if (!inventory.getItem(INPUT_SLOT).isEmpty()){
				inventory.setItem(INPUT_SLOT, ItemStack.EMPTY);
			}
		}

		if (inventory.hasChanged()) {
			syncWithAll();
			inventory.resetHasChanged();
		}
	}

	@Override
	public boolean isEmpty() {
		return getCurrentCapacity() == 0;
	}

	@Override
	public boolean canPlaceItemThroughFace(int index, ItemStack stack, @Nullable Direction direction) {
		return super.canPlaceItemThroughFace(index, stack, direction) && canPlaceItem(INPUT_SLOT, stack);
	}

	@Override
	public void loadAdditional(CompoundTag view, HolderLookup.Provider registries) {
		super.loadAdditional(view, registries);

		if (view.contains("unitType")) {
			this.type = TRContent.StorageUnit.valueOf(view.getString("unitType"));
			configureEntity(type);
		} else {
			this.type = TRContent.StorageUnit.QUANTUM;
		}

		storeItemStack = ItemStack.EMPTY;

		NbtHelper.read(view, "storedStack", ItemStack.CODEC, registries).ifPresent(stack -> {
			storeItemStack = stack;
		});

		if (!storeItemStack.isEmpty()) {
			storeItemStack.setCount(Math.min(view.getInt("storedQuantity"), this.maxCapacity));
		}

		// Renderer only
		storedAmount = view.getInt("totalStoredAmount");

		NbtHelper.read(view, "lockedItem", ItemStack.CODEC, registries).ifPresent(stack -> {
			lockedItemStack = stack;
		});
	}

	@Override
	public void saveAdditional(CompoundTag view, HolderLookup.Provider registries) {
		super.saveAdditional(view, registries);

		view.putString("unitType", this.type.name());

		if (!storeItemStack.isEmpty()) {
			ItemStack temp = storeItemStack.copy();
			if (storeItemStack.getCount() > storeItemStack.getMaxStackSize()) {
				temp.setCount(storeItemStack.getMaxStackSize());
			}
			NbtHelper.store(view, "storedStack", ItemStack.CODEC, temp, registries);
			view.putInt("storedQuantity", Math.min(storeItemStack.getCount(), maxCapacity));
		} else {
			view.putInt("storedQuantity", 0);
		}

		// Renderer only
		view.putInt("totalStoredAmount", getCurrentCapacity());

		if (isLocked()) {
			NbtHelper.store(view, "lockedItem", ItemStack.CODEC, lockedItemStack, registries);
		}
	}

	@Override
	public void onBreak(Level world, Player playerEntity, BlockPos blockPos, BlockState blockState) {
		super.onBreak(world, playerEntity, blockPos, blockState);

		// No need to drop anything for creative peeps
		if (type == TRContent.StorageUnit.CREATIVE) {
			this.inventory.clearContent();
			return;
		}

		if (storeItemStack != ItemStack.EMPTY) {
			if (storeItemStack.getMaxStackSize() == 64) {
				// Drop stacks (In one clump, reduce lag)
				WorldUtils.dropItem(storeItemStack, world, worldPosition);
			} else {
				int size = storeItemStack.getMaxStackSize();

				for (int i = 0; i < storeItemStack.getCount() / size; i++) {
					ItemStack toDrop = storeItemStack.copy();
					toDrop.setCount(size);
					WorldUtils.dropItem(toDrop, world, worldPosition);
				}

				if (storeItemStack.getCount() % size != 0) {
					ItemStack toDrop = storeItemStack.copy();
					toDrop.setCount(storeItemStack.getCount() % size);
					WorldUtils.dropItem(toDrop, world, worldPosition);
				}

			}
		}

		// Inventory gets dropped automatically
	}

	@Override
	public boolean canPlaceItem(int slot, ItemStack inputStack) {
		if (slot != INPUT_SLOT) {
			return false;
		}
		if (inputStack == ItemStack.EMPTY) {
			return false;
		}
		// Do not allow player heads into storage due to lag. Fix #2888
		if (inputStack.getItem() instanceof PlayerHeadItem) {
			return false;
		}
		// do not allow other storage units to avoid NBT overflow. Fix #2580
		if (inputStack.is(TRContent.ItemTags.STORAGE_UNITS)) {
			return false;
		}

		if (isLocked()) {
			//allow shulker bundle extraction when locked
			if (ItemUtils.canExtractAnyFromShulker(inputStack, lockedItemStack)) {
				return true;
			}
			return ItemUtils.isItemEqual(lockedItemStack, inputStack, true, true);
		}

		if (isEmpty()){
			return true;
		}

		return ItemUtils.isItemEqual(getStoredStack(), inputStack, true, true);
	}

	@Override
	public boolean canBeUpgraded() {
		return false;
	}

	// InventoryProvider
	@Override
	public RebornInventory<StorageUnitBaseBlockEntity> getInventory() {
		return inventory;
	}

	// IToolDrop
	@Override
	public ItemStack getToolDrop(Player entityPlayer) {
		ItemStack dropStack = new ItemStack(getBlockType(), 1);
		if (level != null){
			saveToItem(dropStack, level.registryAccess());
		}

		return dropStack;
	}

	// IListInfoProvider
	@Override
	public void addInfo(final List<Component> info, final boolean isReal, boolean hasData) {
		if (isReal || hasData) {
			if (!this.isEmpty()) {
				info.add(
						Component.literal(String.valueOf(this.getCurrentCapacity()))
								.append(Component.translatable("techreborn.tooltip.unit.divider"))
								.append(this.getStoredStack().getHoverName())
				);
			} else {
				info.add(Component.translatable("techreborn.tooltip.unit.empty"));
			}
		}

		info.add(
				Component.translatable("techreborn.tooltip.unit.capacity")
						.withStyle(ChatFormatting.GRAY)
						.append(
								Component.literal(String.valueOf(this.getMaxCapacity()))
										.withStyle(ChatFormatting.GOLD)
										.append(" ")
										.append(Component.translatable("techreborn.tooltip.unit.items"))
										.append(" (")
										.append(String.valueOf(this.getMaxCapacity() / 64))
										.append(" ")
										.append(Component.translatable("techreborn.tooltip.unit.stacks"))
										.append(")")
						)
		);
	}

	// BuiltScreenHandlerProvider
	@Override
	public BuiltScreenHandler createScreenHandler(int syncID, final Player playerEntity) {
		return new ScreenHandlerBuilder("chest").player(playerEntity.getInventory()).inventory().hotbar().addInventory()
				.blockEntity(this)
				.slot(INPUT_SLOT, 100, 53)
				.outputSlot(OUTPUT_SLOT, 140, 53)
				.sync(ByteBufCodecs.INT, this::isLockedInt, this::setLockedInt)
				.sync(ByteBufCodecs.COMPOUND_TAG, this::getStoredStackNBT, this::setStoredStackFromNBT)
				.sync(ByteBufCodecs.INT, this::getStoredAmount, this::setStoredAmount)
				.sync(ByteBufCodecs.INT, this::getMaxCapacity, this::setMaxCapacity)
				.addInventory().create(this, syncID);

		// Note that inventory is synced, and it gets the stack from that
	}

	// The int methods are only for ContainerBuilder.sync()
	private int isLockedInt() {
		return isLocked() ? 1 : 0;
	}

	private void setLockedInt(int lockedInt) {
		setLocked(lockedInt == 1);
	}

	public int getStoredAmount() {
		return this.getCurrentCapacity();
	}

	public void setStoredAmount(int storedAmount) {
		this.storedAmount = storedAmount;
	}

	// Sync between server/client if configs are mis-matched.
	public int getMaxCapacity() {
		return this.maxCapacity;
	}

	public void setMaxCapacity(int maxCapacity) {
		this.maxCapacity = maxCapacity;
		this.serverCapacity = maxCapacity;
	}

	public CompoundTag getStoredStackNBT() {
		CompoundTag tag = new CompoundTag();
		ItemStack stack = getStoredStack();

		tag.putInt("count", stack.getCount());

		if (!stack.isEmpty()) {
			// We are not allowed to serialize empty or large stacks
			ItemStack singleStack = stack.copy();
			singleStack.setCount(1);
			NbtHelper.store(tag, "item", ItemStack.CODEC, singleStack, level.registryAccess());
		}

		return tag;
	}

	public void setStoredStackFromNBT(CompoundTag tag) {
		if (!tag.contains("item")) {
			storeItemStack = ItemStack.EMPTY;
		} else {
			storeItemStack = NbtHelper.read(tag, "item", ItemStack.CODEC, level.registryAccess()).orElse(ItemStack.EMPTY);
		}

		storeItemStack.setCount(tag.getInt("count"));
	}

	@Override
	public IItemHandler getExposedItems(@Nullable Direction side) {
		return new CombinedInvWrapper(
			new StoredItemHandler(side),
			TransferCapabilities.getContainerItems(this, side)
		);
	}

	private class StoredItemHandler implements IItemHandlerModifiable {
		private final Direction side;

		private StoredItemHandler(@Nullable Direction side) {
			// Quick fix to handle null sides. https://github.com/TechReborn/TechReborn/issues/3175
			this.side = side != null ? side : Direction.DOWN;
		}

		@Override
		public int getSlots() {
			return 1;
		}

		@Override
		public ItemStack getStackInSlot(int slot) {
			return storeItemStack;
		}

		@Override
		public void setStackInSlot(int slot, ItemStack stack) {
			// Ensure we maintain reference equality to EMPTY
			storeItemStack = stack.isEmpty() ? ItemStack.EMPTY : stack;
			inventory.setHasChanged();
		}

		@Override
		public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
			if (stack.isEmpty() || !isItemValid(slot, stack)) {
				return stack;
			}
			if (!storeItemStack.isEmpty() && !ItemStack.isSameItemSameComponents(storeItemStack, stack)) {
				return stack;
			}
			// Subtract capacity of output slot
			int space = maxCapacity - stack.getMaxStackSize() - storeItemStack.getCount();
			int inserted = Math.min(space, stack.getCount());
			if (inserted <= 0) {
				return stack;
			}
			if (!simulate) {
				setStackInSlot(slot, stack.copyWithCount(storeItemStack.getCount() + inserted));
			}
			return stack.copyWithCount(stack.getCount() - inserted);
		}

		@Override
		public ItemStack extractItem(int slot, int amount, boolean simulate) {
			// Check extraction with the same rules as the output slot
			if (amount <= 0 || storeItemStack.isEmpty() || !canTakeItemThroughFace(OUTPUT_SLOT, storeItemStack, side)) {
				return ItemStack.EMPTY;
			}
			int extracted = Math.min(amount, Math.min(storeItemStack.getCount(), storeItemStack.getMaxStackSize()));
			ItemStack stack = storeItemStack.copyWithCount(extracted);
			if (!simulate) {
				setStackInSlot(slot, storeItemStack.copyWithCount(storeItemStack.getCount() - extracted));
			}
			return stack;
		}

		@Override
		public int getSlotLimit(int slot) {
			return maxCapacity - storeItemStack.getMaxStackSize();
		}

		@Override
		public boolean isItemValid(int slot, ItemStack stack) {
			// Check insertion with the same rules as the input slot
			return canPlaceItemThroughFace(INPUT_SLOT, stack, side);
		}
	}
}
