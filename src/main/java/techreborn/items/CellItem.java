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

package techreborn.items;

import net.neoforged.neoforge.fluids.capability.IFluidHandlerItem;
import net.neoforged.neoforge.fluids.FluidStack;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidType;
import org.jspecify.annotations.Nullable;
import reborncore.common.fluid.FluidUtils;
import reborncore.common.fluid.container.ItemFluidInfo;
import techreborn.init.TRContent;
import techreborn.init.TRItemSettings;

public class CellItem extends Item implements ItemFluidInfo {

	private final Fluid fluid;

	public CellItem(String name, Fluid fluid) {
		super(TRItemSettings.item(name).stacksTo(16));
		this.fluid = fluid;
	}

	public Fluid getCellFluid() {
		return fluid;
	}

	public boolean isEmpty() {
		return fluid == Fluids.EMPTY;
	}

	@SuppressWarnings("deprecation")
	private void playEmptyingSound(@Nullable Player playerEntity, LevelAccessor world, BlockPos blockPos, Fluid fluid) {
		SoundEvent soundEvent = fluid.is(FluidTags.LAVA) ? SoundEvents.BUCKET_EMPTY_LAVA : SoundEvents.BUCKET_EMPTY;
		world.playSound(playerEntity, blockPos, soundEvent, SoundSource.BLOCKS, 1.0F, 1.0F);
	}

	private void insertOrDropStack(Player playerEntity, ItemStack stack) {
		if (!playerEntity.getInventory().add(stack)) {
			playerEntity.spawnAtLocation(stack);
		}
	}

	public boolean placeFluid(@Nullable Player player, Level world, BlockPos pos, @Nullable BlockHitResult hitResult, ItemStack filledCell) {
		if (fluid == Fluids.EMPTY) {
			return false;
		}

		BlockState blockState = world.getBlockState(pos);
		boolean canPlace = blockState.canBeReplaced(fluid);

		if (!blockState.isAir() && !canPlace && (!(blockState.getBlock() instanceof LiquidBlockContainer) || !((LiquidBlockContainer) blockState.getBlock()).canPlaceLiquid(player, world, pos, blockState, fluid))) {
			return hitResult != null && this.placeFluid(player, world, hitResult.getBlockPos().relative(hitResult.getDirection()), null, filledCell);
		} else {
			@SuppressWarnings("deprecation")
			boolean evaporates = world.dimensionType().ultraWarm() && fluid.is(FluidTags.WATER);
			if (evaporates) {
				int i = pos.getX();
				int j = pos.getY();
				int k = pos.getZ();
				world.playSound(player, pos, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F, 2.6F + (world.getRandom().nextFloat() - world.getRandom().nextFloat()) * 0.8F);

				for (int l = 0; l < 8; ++l) {
					world.addParticle(ParticleTypes.LARGE_SMOKE, (double) i + Math.random(), (double) j + Math.random(), (double) k + Math.random(), 0.0D, 0.0D, 0.0D);
				}
			} else if (blockState.getBlock() instanceof LiquidBlockContainer && fluid == Fluids.WATER) {
				if (((LiquidBlockContainer) blockState.getBlock()).placeLiquid(world, pos, blockState, ((FlowingFluid) fluid).getSource(false))) {
					this.playEmptyingSound(player, world, pos, fluid);
				}
			} else {
				if (!world.isClientSide() && canPlace && !blockState.liquid()) {
					world.destroyBlock(pos, true);
				}

				this.playEmptyingSound(player, world, pos, fluid);
				world.setBlock(pos, fluid.defaultFluidState().createLegacyBlock(), 11);
			}
			return true;
		}
	}

	@Override
	public Component getName(ItemStack itemStack) {
		if (fluid != Fluids.EMPTY) {
			return Component.literal(Component.translatable("item.techreborn.cell.fluid").getString().replace("$fluid$", FluidUtils.getFluidName(fluid)));
		}
		return super.getName(itemStack);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand) {
		ItemStack stack = player.getItemInHand(hand);

		BlockHitResult hitResult = getPlayerPOVHitResult(world, player, fluid == Fluids.EMPTY ? ClipContext.Fluid.SOURCE_ONLY : ClipContext.Fluid.NONE);
		if (hitResult.getType() == HitResult.Type.MISS || !(fluid instanceof FlowingFluid || Fluids.EMPTY == fluid)) {
			return InteractionResultHolder.pass(stack);
		}
		if (hitResult.getType() != HitResult.Type.BLOCK) {
			return InteractionResultHolder.pass(stack);
		}

		BlockPos hitPos = hitResult.getBlockPos();
		if (!world.mayInteract(player, hitPos)) {
			return InteractionResultHolder.fail(stack);
		}

		Direction side = hitResult.getDirection();
		BlockPos placePos = hitPos.relative(side);
		if (!player.mayUseItemAt(placePos, side, stack)) {
			return InteractionResultHolder.fail(stack);
		}

		BlockState hitState = world.getBlockState(hitPos);

		if (fluid == Fluids.EMPTY) {
			if (!(hitState.getBlock() instanceof BucketPickup fluidDrainable)) {
				return InteractionResultHolder.fail(stack);
			}
			ItemStack itemStack = fluidDrainable.pickupBlock(player, world, hitPos, hitState);
			if (!itemStack.isEmpty() && itemStack.getItem() instanceof ItemFluidInfo) {
				Fluid drainFluid = ((ItemFluidInfo) itemStack.getItem()).getFluid(itemStack);
				fluidDrainable.getPickupSound().ifPresent((sound) -> player.playSound(sound, 1.0F, 1.0F));
				world.gameEvent(player, GameEvent.FLUID_PICKUP, hitPos);
				ItemStack filledCell = TRContent.Cells.getCellByFluid(drainFluid).getStack();
				ItemStack resultStack = ItemUtils.createFilledResult(stack, player, filledCell, false);
				return InteractionResultHolder.sidedSuccess(resultStack, world.isClientSide());
			}
		} else {
			placePos = hitState.getBlock() instanceof LiquidBlockContainer ? hitPos : placePos;
			if (this.placeFluid(player, world, placePos, hitResult, stack)) {
				if (player.getAbilities().instabuild) {
					return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
				}

				if (stack.getCount() == 1) {
					return InteractionResultHolder.sidedSuccess(getEmpty(), world.isClientSide());
				} else {
					stack.shrink(1);
					if (!world.isClientSide()) {
						insertOrDropStack(player, getEmpty());
					}

					return InteractionResultHolder.sidedSuccess(stack, world.isClientSide());
				}
			}
		}

		return InteractionResultHolder.fail(stack);
	}

	// ItemFluidInfo
	@Override
	public ItemStack getEmpty() {
		return new ItemStack(TRContent.Cells.EMPTY.asItem());
	}

	@Override
	public ItemStack getFull(Fluid fluid) {
		return TRContent.Cells.getCellByFluid(fluid).getStack();
	}

	@Override
	public Fluid getFluid(ItemStack itemStack) {
		return fluid;
	}

	public static class CellStorage implements IFluidHandlerItem {
		private ItemStack container;

		public CellStorage(ItemStack container) {
			this.container = container;
		}

		private FluidStack getFluid() {
			if (!(container.getItem() instanceof CellItem cell) || cell.isEmpty()) {
				return FluidStack.EMPTY;
			}

			return new FluidStack(cell.getCellFluid(), FluidType.BUCKET_VOLUME);
		}

		@Override
		public ItemStack getContainer() {
			return container;
		}

		@Override
		public int getTanks() {
			return 1;
		}

		@Override
		public FluidStack getFluidInTank(int tank) {
			return getFluid();
		}

		@Override
		public int getTankCapacity(int tank) {
			return FluidType.BUCKET_VOLUME;
		}

		@Override
		public boolean isFluidValid(int tank, FluidStack stack) {
			return TRContent.Cells.getCellByFluid(stack.getFluid()) != TRContent.Cells.EMPTY;
		}

		@Override
		public int fill(FluidStack resource, FluidAction action) {
			if (container.getCount() != 1 || !getFluid().isEmpty() || resource.getAmount() < FluidType.BUCKET_VOLUME || !isFluidValid(0, resource)) {
				return 0;
			}

			if (action.execute()) {
				container = TRContent.Cells.getCellByFluid(resource.getFluid()).getStack();
			}

			return FluidType.BUCKET_VOLUME;
		}

		@Override
		public FluidStack drain(FluidStack resource, FluidAction action) {
			if (!FluidStack.isSameFluidSameComponents(resource, getFluid())) {
				return FluidStack.EMPTY;
			}

			return drain(resource.getAmount(), action);
		}

		@Override
		public FluidStack drain(int maxDrain, FluidAction action) {
			FluidStack drained = getFluid();

			if (container.getCount() != 1 || drained.isEmpty() || maxDrain < FluidType.BUCKET_VOLUME) {
				return FluidStack.EMPTY;
			}

			if (action.execute()) {
				container = TRContent.Cells.EMPTY.getStack();
			}

			return drained;
		}
	}
}
