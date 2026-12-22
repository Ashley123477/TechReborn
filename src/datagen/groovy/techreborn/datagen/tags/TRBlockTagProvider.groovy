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

package techreborn.datagen.tags

import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.neoforged.neoforge.common.data.BlockTagsProvider
import net.minecraft.world.level.block.Blocks
import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.core.registries.Registries
import net.minecraft.core.HolderLookup
import net.minecraft.tags.BlockTags
import net.minecraft.tags.TagKey
import net.minecraft.resources.ResourceLocation
import techreborn.init.ModFluids
import techreborn.init.TRContent

import java.util.concurrent.CompletableFuture

class TRBlockTagProvider extends BlockTagsProvider {

	TRBlockTagProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registriesFuture, ExistingFileHelper fileHelper) {
		super(output, registriesFuture, "techreborn", fileHelper)
	}

	@Override
	protected void addTags(HolderLookup.Provider lookup) {
		tag(TRContent.BlockTags.DRILL_MINEABLE)
			.addOptionalTag(BlockTags.MINEABLE_WITH_PICKAXE)
			.addOptionalTag(BlockTags.MINEABLE_WITH_SHOVEL)

		tag(TRContent.BlockTags.JACKHAMMER_MINEABLE)
			.addOptionalTag(BlockTags.BASE_STONE_NETHER)
			.addOptionalTag(BlockTags.BASE_STONE_OVERWORLD)
			.addOptionalTag(BlockTags.DIRT)
			.addOptionalTag(BlockTags.ICE)
			.addOptionalTag(BlockTags.SNOW)
			.addOptionalTag(BlockTags.NYLIUM)
			.addOptionalTag(BlockTags.WART_BLOCKS)
			.addOptionalTag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c","stone")))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.END_STONE))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.SAND))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.RED_SAND))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.SANDSTONE))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.RED_SANDSTONE))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.GRAVEL))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.CALCITE))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.SNOW))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.SOUL_SAND))
			.addOptional(BuiltInRegistries.BLOCK.getKey(Blocks.SOUL_SOIL))

		tag(TRContent.BlockTags.OMNI_TOOL_MINEABLE)
			.addTag(TRContent.BlockTags.DRILL_MINEABLE)
			.addOptionalTag(BlockTags.MINEABLE_WITH_AXE)
		// TODO 1.20.5
//			.addOptionalTag(FabricMineableTags.SHEARS_MINEABLE.id())
//			.addOptionalTag(FabricMineableTags.SWORD_MINEABLE.id())

		tag(BlockTags.MINEABLE_WITH_HOE)
			.add(TRContent.RUBBER_LEAVES)

		TRContent.Ores.values().each {
			tag(BlockTags.MINEABLE_WITH_PICKAXE)
				.add(it.block)
		}

		TRContent.Ores.values().each {
			tag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "ores")))
				.add(it.block)
		}

		TRContent.StorageBlocks.values().each {
			tag(BlockTags.MINEABLE_WITH_PICKAXE)
				.add(it.block, it.stairsBlock, it.slabBlock, it.wallBlock)
		}

		TRContent.MachineBlocks.values().each {
			tag(BlockTags.MINEABLE_WITH_PICKAXE)
				.add(it.casing)
		}

		tag(BlockTags.MINEABLE_WITH_PICKAXE)
			.add(TRContent.COPPER_WALL)

		tag(BlockTags.FENCES)
			.add(TRContent.RUBBER_FENCE)
			.add(TRContent.REFINED_IRON_FENCE)

		tag(BlockTags.GUARDED_BY_PIGLINS)
			.add(TRContent.StorageBlocks.ELECTRUM.block)

		tag(BlockTags.LEAVES)
			.add(TRContent.RUBBER_LEAVES)

		tag(TRContent.BlockTags.RUBBER_LOGS)
			.add(TRContent.RUBBER_LOG)
			.add(TRContent.RUBBER_LOG_STRIPPED)
			.add(TRContent.RUBBER_WOOD)
			.add(TRContent.STRIPPED_RUBBER_WOOD)

		tag(BlockTags.LOGS_THAT_BURN)
			.addTag(TRContent.BlockTags.RUBBER_LOGS)

		tag(BlockTags.PLANKS)
			.add(TRContent.RUBBER_PLANKS)

		tag(BlockTags.SAPLINGS)
			.add(TRContent.RUBBER_SAPLING)

		tag(BlockTags.SLABS)
			.add(TRContent.RUBBER_SLAB)

		TRContent.StorageBlocks.values().each {
			tag(BlockTags.SLABS)
				.add(it.slabBlock)
		}

		tag(BlockTags.STAIRS)
			.add(TRContent.RUBBER_STAIR)

		TRContent.StorageBlocks.values().each {
			tag(BlockTags.STAIRS)
				.add(it.stairsBlock)
		}

		TRContent.StorageBlocks.values().each {
			tag(BlockTags.WALLS)
				.add(it.wallBlock)
		}

		tag(BlockTags.WALLS)
			.add(TRContent.COPPER_WALL)

		tag(BlockTags.WOODEN_BUTTONS)
			.add(TRContent.RUBBER_BUTTON)

		tag(BlockTags.WOODEN_DOORS)
			.add(TRContent.RUBBER_DOOR)

		tag(BlockTags.WOODEN_FENCES)
			.add(TRContent.RUBBER_FENCE)

		tag(BlockTags.WOODEN_PRESSURE_PLATES)
			.add(TRContent.RUBBER_PRESSURE_PLATE)

		tag(BlockTags.WOODEN_SLABS)
			.add(TRContent.RUBBER_SLAB)

		tag(BlockTags.WOODEN_STAIRS)
			.add(TRContent.RUBBER_STAIR)

		tag(BlockTags.WOODEN_TRAPDOORS)
			.add(TRContent.RUBBER_TRAPDOOR)

		ModFluids.values().each {
			tag(BlockTags.REPLACEABLE)
			.add(it.block)
		}

		tag(TRContent.BlockTags.NONE_SOLID_COVERS)
			.addOptionalTag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("ae2", "whitelisted/facades")))
			.addTag(TagKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath("c", "glass_blocks")))
	}
}
