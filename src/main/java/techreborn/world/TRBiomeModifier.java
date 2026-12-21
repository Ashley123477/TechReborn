/*
 * This file is part of TechReborn, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TechReborn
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

package techreborn.world;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BiomeTags;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.GenerationStep;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.neoforged.neoforge.common.world.BiomeModifier;
import net.neoforged.neoforge.common.world.ModifiableBiomeInfo;
import net.neoforged.neoforge.server.ServerLifecycleHooks;
import techreborn.config.TechRebornConfig;

public record TRBiomeModifier(HolderGetter<PlacedFeature> features) implements BiomeModifier {
	public static final MapCodec<TRBiomeModifier> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
		RegistryOps.<PlacedFeature, TRBiomeModifier>retrieveGetter(Registries.PLACED_FEATURE)
	).apply(instance, TRBiomeModifier::new));

	@Override
	public void modify(Holder<Biome> biome, Phase phase, ModifiableBiomeInfo.BiomeInfo.Builder builder) {
		if (phase != Phase.ADD) {
			return;
		}
		if (TechRebornConfig.enableOreGeneration) {
			for (TROreFeatureConfig feature : WorldGenerator.ORE_FEATURES) {
				if (canGenerateIn(biome, feature.ore().distribution.dimension.dimension)) {
					addFeature(builder, GenerationStep.Decoration.UNDERGROUND_ORES, feature.placedFeature());
				}
			}
		}
		if (TechRebornConfig.enableRubberTreeGeneration
			&& (biome.is(BiomeTags.IS_FOREST) || biome.is(BiomeTags.IS_TAIGA) || biome.is(Biomes.SWAMP))) {
			addFeature(builder, GenerationStep.Decoration.VEGETAL_DECORATION, WorldGenerator.RUBBER_TREE_PATCH_PLACED_FEATURE);
		}
		if (TechRebornConfig.enableOilLakeGeneration && biome.is(BiomeTags.IS_OVERWORLD)) {
			addFeature(builder, GenerationStep.Decoration.LAKES, WorldGenerator.OIL_LAKE_PLACED_FEATURE);
		}
	}

	private void addFeature(ModifiableBiomeInfo.BiomeInfo.Builder builder, GenerationStep.Decoration step, ResourceKey<PlacedFeature> feature) {
		builder.getGenerationSettings().addFeature(step, features.getOrThrow(feature));
	}

	// so modded biomes work too
	private static boolean canGenerateIn(Holder<Biome> biome, ResourceKey<LevelStem> dimension) {
		return ServerLifecycleHooks.getCurrentServer().registryAccess().lookupOrThrow(Registries.LEVEL_STEM).get(dimension)
			.map(stem -> stem.value().generator().getBiomeSource().possibleBiomes().contains(biome))
			.orElse(false);
	}

	@Override
	public MapCodec<TRBiomeModifier> codec() {
		return CODEC;
	}
}
