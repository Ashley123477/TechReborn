/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2025 TeamReborn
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

package reborncore.client.gui.element;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;

public class MachineFaceElementRenderer {
	private static final Direction[] DIRECTIONS = Direction.values();
	private static final int VERTEX_SIZE = DefaultVertexFormat.BLOCK.getVertexSize() / Integer.BYTES;
	public static final List<ResourceLocation> BLACKLIST = new ArrayList<>();

	public static void render(GuiGraphics drawContext, BakedModel model, BlockState state, int x, int y) {
		final List<BakedQuad> quads = new ArrayList<>();
		for (Direction direction : DIRECTIONS) {
			quads.addAll(model.getQuads(state, direction, RandomSource.create(42L), ModelData.EMPTY, null));
		}
		quads.addAll(model.getQuads(state, null, RandomSource.create(42L), ModelData.EMPTY, null));

		drawContext.flush();
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderTexture(0, TextureAtlas.LOCATION_BLOCKS);
		RenderSystem.setShaderColor(1F, 1F, 1F, 1F);
		RenderSystem.disableCull();

		final BufferBuilder buffer = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		final Matrix4f pose = drawContext.pose().last().pose();
		for (BakedQuad quad : quads) {
			if (BLACKLIST.contains(quad.getSprite().contents().name())) {
				continue;
			}
			for (Face face : Face.values()) {
				if (quad.getDirection() == face.direction) {
					face.draw(buffer, pose, quad.getVertices(), x, y);
				}
			}
		}

		final MeshData mesh = buffer.build();
		if (mesh != null) {
			BufferUploader.drawWithShader(mesh);
		}
		RenderSystem.enableCull();
	}

	private enum Face {
		LEFT(Direction.EAST, 4, 23),
		TOP(Direction.UP, 23, 4),
		FRONT(Direction.NORTH, 23, 23),
		BOTTOM(Direction.DOWN, 23, 42),
		RIGHT(Direction.EAST, 42, 23),
		BACK(Direction.SOUTH, 42, 42);

		private final Direction direction;
		private final int left;
		private final int top;

		Face(Direction direction, int left, int top) {
			this.direction = direction;
			this.left = left;
			this.top = top;
		}

		private void draw(BufferBuilder buffer, Matrix4f pose, int[] vertices, int x, int y) {
			for (int i = 0; i + VERTEX_SIZE <= vertices.length; i += VERTEX_SIZE) {
				final float modelX = Float.intBitsToFloat(vertices[i]);
				final float modelY = Float.intBitsToFloat(vertices[i + 1]);
				final float modelZ = Float.intBitsToFloat(vertices[i + 2]);
				final float u = Float.intBitsToFloat(vertices[i + 4]);
				final float v = Float.intBitsToFloat(vertices[i + 5]);

				final float across = switch (this) {
					case LEFT, RIGHT -> modelZ;
					case BACK -> 1 - modelX;
					default -> modelX;
				};
				final float up = switch (this) {
					case TOP -> modelZ;
					case BOTTOM -> 1 - modelZ;
					default -> modelY;
				};
				buffer.addVertex(pose, x + left + 16 - 16 * across, y + top + 16 - 16 * up, 0).setUv(u, v);
			}
		}
	}
}
