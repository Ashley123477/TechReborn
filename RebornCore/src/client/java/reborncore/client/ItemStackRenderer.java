/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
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

package reborncore.client;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.fml.loading.FMLPaths;
import org.lwjgl.opengl.GL11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Initially taken from https://github.com/JamiesWhiteShirt/developer-mode/tree/experimental-item-render
 * and then ported to 1.15
 * Thanks 2xsaiko for fixing the lighting + odd issues above
 */
public class ItemStackRenderer implements LayeredDraw.Layer {
	private static final int SIZE = 512;

	@Override
	public void render(GuiGraphics drawContext, DeltaTracker tickCounter) {
		if (!ItemStackRenderManager.RENDER_QUEUE.isEmpty()) {
			ItemStack itemStack = ItemStackRenderManager.RENDER_QUEUE.remove();
			export(drawContext, itemStack, ItemStackRenderManager.RENDER_QUEUE.size());
		}
	}

	private void export(GuiGraphics drawContext, ItemStack stack, int queue) {
		Minecraft client = Minecraft.getInstance();
		RenderTarget framebuffer = client.getMainRenderTarget();

		// clear background
		drawContext.flush();
		RenderSystem.clearColor(0, 0, 0, 0);
		RenderSystem.clear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, Minecraft.ON_OSX);

		// draw info
		Window window = client.getWindow();
		float scaleFactor = (float) window.getGuiScale();
		final int drawSize = Math.min(Math.min(framebuffer.width, framebuffer.height), SIZE);
		int left = (int) (drawSize / scaleFactor) + 5;
		ResourceLocation identifier = BuiltInRegistries.ITEM.getKey(stack.getItem());
		drawContext.drawString(client.font, "Rendering " + identifier, left, 5, -1, false);
		drawContext.drawString(client.font, queue + " items left", left, 15, -1, false);

		// draw item stack
		float drawScale = drawSize / (16 * scaleFactor);
		drawContext.pose().pushPose();
		drawContext.pose().scale(drawScale, drawScale, 1);
		drawContext.renderItem(stack, 0, 0);
		drawContext.pose().popPose();
		drawContext.flush();

		// export image
		Path path = FMLPaths.GAMEDIR.get().resolve("item_renderer")
			.resolve(identifier.getNamespace()).resolve(identifier.getPath() + ".png");
		try (NativeImage screen = new NativeImage(framebuffer.width, framebuffer.height, false);
			NativeImage image = new NativeImage(SIZE, SIZE, false)) {
			RenderSystem.bindTexture(framebuffer.getColorTextureId());
			screen.downloadTexture(0, false);
			screen.flipY();
			screen.resizeSubRectTo(0, 0, drawSize, drawSize, image);
			Files.createDirectories(path.getParent());
			image.writeToFile(path);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}
}
