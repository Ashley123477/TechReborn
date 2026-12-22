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

package techreborn.client.render;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jspecify.annotations.Nullable;
import reborncore.common.fluid.container.ItemFluidInfo;
import techreborn.TechReborn;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;

public class FluidContainerModel implements IUnbakedGeometry<FluidContainerModel> {
	public static final ResourceLocation ID = ResourceLocation.fromNamespaceAndPath(TechReborn.MOD_ID, "fluid_container");

	private final ResourceLocation base;
	private final ResourceLocation background;
	private final Optional<ResourceLocation> glass;

	private FluidContainerModel(ResourceLocation base, ResourceLocation background, Optional<ResourceLocation> glass) {
		this.base = base;
		this.background = background;
		this.glass = glass;
	}

	public static Fluid getFluid(ItemStack stack) {
		return stack.getItem() instanceof ItemFluidInfo fluidInfo ? fluidInfo.getFluid(stack) : Fluids.EMPTY;
	}

	public static int getColor(ItemStack stack, int tintIndex) {
		final Fluid fluid = getFluid(stack);
		if (tintIndex != 0 || fluid == Fluids.EMPTY) {
			return -1;
		}
		return IClientFluidTypeExtensions.of(fluid).getTintColor() | 0xFF000000;
	}

	@Override
	public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
		modelGetter.apply(base).resolveParents(modelGetter);
		modelGetter.apply(background).resolveParents(modelGetter);
		glass.ifPresent(model -> modelGetter.apply(model).resolveParents(modelGetter));
	}

	@Override
	public BakedModel bake(IGeometryBakingContext context, ModelBaker baker, Function<Material, TextureAtlasSprite> spriteGetter, ModelState modelState, ItemOverrides overrides) {
		final BakedModel baseModel = bakePart(baker, base, modelState, spriteGetter);
		final List<BakedQuad> baseQuads = getQuads(baseModel);
		final List<BakedQuad> glassQuads = glass.map(model -> getQuads(bakePart(baker, model, modelState, spriteGetter))).orElse(List.of());

		final List<BakedQuad> emptyQuads = new ArrayList<>(getQuads(bakePart(baker, background, modelState, spriteGetter)));
		emptyQuads.addAll(baseQuads);
		emptyQuads.addAll(glassQuads);

		final ItemOverrides fluidOverrides = new FluidOverrides(fluid -> {
			final ResourceLocation texture = IClientFluidTypeExtensions.of(fluid).getStillTexture();
			final TextureAtlasSprite sprite = spriteGetter.apply(ClientHooks.getBlockMaterial(texture));
			final List<BakedQuad> quads = new ArrayList<>(withTint(getQuads(bakePart(baker, background, modelState, material -> sprite)), 0));
			quads.addAll(withTint(baseQuads, -1));
			quads.addAll(glassQuads);
			return build(baseModel, quads, ItemOverrides.EMPTY);
		});
		return build(baseModel, emptyQuads, fluidOverrides);
	}

	private static BakedModel bakePart(ModelBaker baker, ResourceLocation id, ModelState modelState, Function<Material, TextureAtlasSprite> spriteGetter) {
		// don't cache, same part gets different sprites
		return baker.bakeUncached(baker.getModel(id), modelState, spriteGetter);
	}

	private static List<BakedQuad> getQuads(BakedModel model) {
		return model.getQuads(null, null, RandomSource.create(42L), ModelData.EMPTY, null);
	}

	private static List<BakedQuad> withTint(List<BakedQuad> quads, int tintIndex) {
		return quads.stream()
			.map(quad -> new BakedQuad(quad.getVertices(), tintIndex, quad.getDirection(), quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()))
			.toList();
	}

	private static BakedModel build(BakedModel base, List<BakedQuad> quads, ItemOverrides overrides) {
		final SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(
			base.useAmbientOcclusion(), base.usesBlockLight(), base.isGui3d(), base.getTransforms(), overrides
		).particle(base.getParticleIcon());
		quads.forEach(builder::addUnculledFace);
		// cutout or see-through fluids look wrong
		return builder.build(new RenderTypeGroup(RenderType.cutout(), Sheets.cutoutBlockSheet()));
	}

	private static class FluidOverrides extends ItemOverrides {
		private final Map<Fluid, BakedModel> models = new ConcurrentHashMap<>();
		private final Function<Fluid, BakedModel> modelBaker;

		private FluidOverrides(Function<Fluid, BakedModel> modelBaker) {
			this.modelBaker = modelBaker;
		}

		@Override
		public BakedModel resolve(BakedModel model, ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity entity, int seed) {
			final Fluid fluid = getFluid(stack);
			return fluid == Fluids.EMPTY ? model : models.computeIfAbsent(fluid, modelBaker);
		}
	}

	public static class Loader implements IGeometryLoader<FluidContainerModel> {
		public static final Loader INSTANCE = new Loader();

		@Override
		public FluidContainerModel read(JsonObject json, JsonDeserializationContext context) {
			return new FluidContainerModel(
				ResourceLocation.parse(GsonHelper.getAsString(json, "base")),
				ResourceLocation.parse(GsonHelper.getAsString(json, "background")),
				json.has("glass") ? Optional.of(ResourceLocation.parse(GsonHelper.getAsString(json, "glass"))) : Optional.empty()
			);
		}
	}
}
