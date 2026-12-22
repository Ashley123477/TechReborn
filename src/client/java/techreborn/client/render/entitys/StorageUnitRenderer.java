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

package techreborn.client.render.entitys;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import techreborn.blockentity.storage.item.StorageUnitBaseBlockEntity;

/**
 * Created by drcrazy on 07-Jan-20 for TechReborn-1.15.
 */
public class StorageUnitRenderer implements BlockEntityRenderer<StorageUnitBaseBlockEntity> {
	private final ItemRenderer itemRenderer;
	private final Font font;

	public StorageUnitRenderer(BlockEntityRendererProvider.Context ctx) {
		this.itemRenderer = ctx.getItemRenderer();
		this.font = ctx.getFont();
	}

	@Override
	public void render(StorageUnitBaseBlockEntity storage, float tickDelta, PoseStack matrices, MultiBufferSource buffers, int light, int overlay) {
		if (storage.getLevel() == null) {
			return;
		}
		final ItemStack stack = storage.getDisplayedStack();
		if (stack.isEmpty()) {
			return;
		}
		// Item rendering
		final Direction direction = storage.getFacing();
		final int lightAbove = LevelRenderer.getLightColor(storage.getLevel(), storage.getBlockPos().relative(direction));
		matrices.pushPose();
		matrices.mulPose(Axis.YP.rotationDegrees((direction.get2DDataValue() - 2) * 90F));
		matrices.scale(0.5F, 0.5F, 0.5F);
		switch (direction) {
			case NORTH, WEST -> matrices.translate(1, 1, 0);
			case SOUTH -> matrices.translate(-1, 1, -2);
			case EAST -> matrices.translate(-1, 1, 2);
		}
		itemRenderer.renderStatic(stack, ItemDisplayContext.FIXED, lightAbove, OverlayTexture.NO_OVERLAY, matrices, buffers, storage.getLevel(), 0);
		matrices.popPose();
		// Text rendering
		matrices.pushPose();
		// Render item only on horizontal facing #2183
		if (Direction.Plane.HORIZONTAL.test(direction)) {
			matrices.translate(0.5, 0.5, 0.5); // Translate center
			matrices.mulPose(Axis.YP.rotationDegrees(-direction.getCounterClockWise().toYRot() + 90)); // Rotate depending on face
			matrices.translate(0, 0, -0.505); // Translate forward
		}
		matrices.scale(-0.01f, -0.01F, -0.01f);
		// Render item count
		drawCentered(Component.literal(String.valueOf(storage.storedAmount)), -4f + 40, matrices, buffers, light);
		// Render name
		drawCentered(Component.literal(stack.getHoverName().getString(18)), -4f - 40, matrices, buffers, light);
		matrices.popPose();
	}

	private void drawCentered(Component text, float y, PoseStack matrices, MultiBufferSource buffers, int light) {
		final FormattedCharSequence sequence = text.getVisualOrderText();
		final float x = (float) (-font.width(sequence) / 2);
		font.drawInBatch(sequence, x, y, 0xFF000000, false, matrices.last().pose(), buffers, Font.DisplayMode.NORMAL, 0, light);
	}
}
