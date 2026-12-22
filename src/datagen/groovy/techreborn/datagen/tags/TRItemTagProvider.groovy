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

import net.minecraft.core.HolderLookup
import net.minecraft.core.registries.Registries
import net.minecraft.data.PackOutput
import net.neoforged.neoforge.common.data.ExistingFileHelper
import net.minecraft.resources.ResourceLocation
import net.minecraft.tags.ItemTags
import net.minecraft.tags.TagKey
import net.minecraft.world.item.Items
import net.minecraft.data.tags.ItemTagsProvider
import net.minecraft.data.tags.TagsProvider
import net.minecraft.world.level.block.Block
import reborncore.common.misc.RebornCoreTags
import techreborn.datagen.TRConventionalTags
import techreborn.init.ModFluids
import techreborn.init.TRContent

import java.util.concurrent.CompletableFuture

class TRItemTagProvider extends ItemTagsProvider {
	TRItemTagProvider(PackOutput dataOutput, CompletableFuture<HolderLookup.Provider> registriesFuture, CompletableFuture<TagsProvider.TagLookup<Block>> blockTags, ExistingFileHelper fileHelper) {
		super(dataOutput, registriesFuture, blockTags, "techreborn", fileHelper)
	}

	@Override
	protected void addTags(HolderLookup.Provider arg) {
		TRContent.Ores.values().each { ore ->
			tag(ore.asTag()).add(ore.asItem())
			tag(TRContent.ItemTags.ORES).add(ore.asItem())
		}
		TRContent.StorageBlocks.values().each { block ->
			tag(block.asTag()).add(block.asItem())
			tag(TRContent.ItemTags.STORAGE_BLOCK).add(block.asItem())
		}
		TRContent.Dusts.values().each { dust ->
			tag(dust.asTag()).add(dust.asItem())
			tag(TRContent.ItemTags.DUSTS).add(dust.asItem())
		}
		TRContent.RawMetals.values().each { raw ->
			tag(raw.asTag()).add(raw.asItem())
			tag(TRContent.ItemTags.RAW_METALS).add(raw.asItem())
		}
		TRContent.SmallDusts.values().each { smallDust ->
			tag(smallDust.asTag()).add(smallDust.asItem())
			tag(TRContent.ItemTags.SMALL_DUSTS).add(smallDust.asItem())
		}
		TRContent.Gems.values().each { gem ->
			tag(gem.asTag()).add(gem.asItem())
			tag(TRContent.ItemTags.GEMS).add(gem.asItem())
		}
		TRContent.Ingots.values().each { ingot ->
			tag(ingot.asTag()).add(ingot.asItem())
			tag(TRContent.ItemTags.INGOTS).add(ingot.asItem())
		}
		tag(TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "ingots")))
			.addTag(TRContent.ItemTags.INGOTS)
		TRContent.Nuggets.values().each { nugget ->
			tag(nugget.asTag()).add(nugget.asItem())
			tag(TRContent.ItemTags.NUGGETS).add(nugget.asItem())
		}
		TRContent.Plates.values().each { plate ->
			tag(plate.asTag()).add(plate.asItem())
			tag(TRContent.ItemTags.PLATES).add(plate.asItem())
		}
		TRContent.StorageUnit.values().each {unit ->
			tag(TRContent.ItemTags.STORAGE_UNITS).add(unit.asItem())
		}

		tag(TRContent.ItemTags.RUBBER_LOGS)
			.add(TRContent.RUBBER_LOG.asItem())
			.add(TRContent.RUBBER_LOG_STRIPPED.asItem())
			.add(TRContent.RUBBER_WOOD.asItem())
			.add(TRContent.STRIPPED_RUBBER_WOOD.asItem())

		tag(TRContent.ItemTags.BRONZE_TOOL_MATERIALS)
			.addTag(TRContent.Ingots.BRONZE.asTag())
		tag(TRContent.ItemTags.RUBY_TOOL_MATERIALS)
			.addTag(TRContent.Gems.RUBY.asTag())
		tag(TRContent.ItemTags.SAPPHIRE_TOOL_MATERIALS)
			.addTag(TRContent.Gems.SAPPHIRE.asTag())
		tag(TRContent.ItemTags.PERIDOT_TOOL_MATERIALS)
			.addTag(TRContent.Gems.PERIDOT.asTag())

		tag(TRConventionalTags.TUFF)
			.add(Items.TUFF)
			.add(Items.CHISELED_TUFF)
			.add(Items.TUFF_BRICKS)
			.add(Items.POLISHED_TUFF)
			.add(Items.CHISELED_TUFF_BRICKS)

		tag(ItemTags.BEACON_PAYMENT_ITEMS)
			.addTag(TRContent.ItemTags.INGOTS)

		tag(ItemTags.CLUSTER_MAX_HARVESTABLES)
			.add(TRContent.BASIC_DRILL)
			.add(TRContent.ADVANCED_DRILL)
			.add(TRContent.INDUSTRIAL_DRILL)
			.add(TRContent.OMNI_TOOL)

		tag(ItemTags.FENCES)
			.add(TRContent.RUBBER_FENCE.asItem())
			.add(TRContent.REFINED_IRON_FENCE.asItem())

		tag(ItemTags.FREEZE_IMMUNE_WEARABLES)
			.add(TRContent.QUANTUM_BOOTS)
			.add(TRContent.QUANTUM_CHESTPLATE)
			.add(TRContent.QUANTUM_LEGGINGS)
			.add(TRContent.QUANTUM_BOOTS)

		tag(ItemTags.IGNORED_BY_PIGLIN_BABIES)
			.add(TRContent.Nuggets.ELECTRUM.asItem())
			.add(TRContent.Ingots.ELECTRUM.asItem())

		tag(ItemTags.LEAVES)
			.add(TRContent.RUBBER_LEAVES.asItem())

		tag(ItemTags.LOGS_THAT_BURN)
			.addTag(TRContent.ItemTags.RUBBER_LOGS)

		tag(ItemTags.PIGLIN_LOVED)
			.add(TRContent.Plates.GOLD.asItem())
			.add(TRContent.Cables.GOLD.asItem())
			.add(TRContent.Cables.INSULATED_GOLD.asItem())
			.add(TRContent.Ingots.ELECTRUM.asItem())
			.add(TRContent.Plates.ELECTRUM.asItem())
			.add(TRContent.StorageBlocks.ELECTRUM.asItem())

		tag(ItemTags.PLANKS)
			.add(TRContent.RUBBER_PLANKS.asItem())

		tag(ItemTags.SAPLINGS)
			.add(TRContent.RUBBER_SAPLING.asItem())

		tag(ItemTags.SLABS)
			.add(TRContent.RUBBER_SLAB.asItem())

		tag(ItemTags.SLABS)
			.add(TRContent.RUBBER_SLAB.asItem())

		TRContent.StorageBlocks.values().each {
			tag(ItemTags.SLABS)
				.add(it.slabBlock.asItem())
		}

		tag(ItemTags.STAIRS)
			.add(TRContent.RUBBER_STAIR.asItem())

		TRContent.StorageBlocks.values().each {
			tag(ItemTags.STAIRS)
				.add(it.stairsBlock.asItem())
		}

		TRContent.StorageBlocks.values().each {
			tag(ItemTags.WALLS)
				.add(it.wallBlock.asItem())
		}

		tag(ItemTags.WALLS)
			.add(TRContent.COPPER_WALL.asItem())

		tag(ItemTags.WOODEN_BUTTONS)
			.add(TRContent.RUBBER_BUTTON.asItem())

		tag(ItemTags.WOODEN_DOORS)
			.add(TRContent.RUBBER_DOOR.asItem())

		tag(ItemTags.WOODEN_FENCES)
			.add(TRContent.RUBBER_FENCE.asItem())

		tag(ItemTags.WOODEN_PRESSURE_PLATES)
			.add(TRContent.RUBBER_PRESSURE_PLATE.asItem())

		tag(ItemTags.WOODEN_SLABS)
			.add(TRContent.RUBBER_SLAB.asItem())

		tag(ItemTags.WOODEN_STAIRS)
			.add(TRContent.RUBBER_STAIR.asItem())

		tag(ItemTags.WOODEN_TRAPDOORS)
			.add(TRContent.RUBBER_TRAPDOOR.asItem())

		tag(RebornCoreTags.WATER_EXPLOSION_ITEM)
			.add(ModFluids.SODIUM.getBucket())

		tag(ItemTags.DURABILITY_ENCHANTABLE)
			.add(TRContent.RED_CELL_BATTERY)
			.add(TRContent.LITHIUM_ION_BATTERY)
			.add(TRContent.ENERGY_CRYSTAL)
			.add(TRContent.LAPOTRON_CRYSTAL)
			.add(TRContent.LAPOTRONIC_ORB)
			.add(TRContent.BASIC_CHAINSAW)
			.add(TRContent.ADVANCED_CHAINSAW)
			.add(TRContent.INDUSTRIAL_CHAINSAW)
			.add(TRContent.BASIC_DRILL)
			.add(TRContent.ADVANCED_DRILL)
			.add(TRContent.INDUSTRIAL_DRILL)
			.add(TRContent.ELECTRIC_TREE_TAP)
			.add(TRContent.BASIC_JACKHAMMER)
			.add(TRContent.ADVANCED_JACKHAMMER)
			.add(TRContent.INDUSTRIAL_JACKHAMMER)
			.add(TRContent.ROCK_CUTTER)
			.add(TRContent.NANOSABER)
			.add(TRContent.OMNI_TOOL)
			.add(TRContent.LITHIUM_ION_BATPACK)
			.add(TRContent.LAPOTRONIC_ORBPACK)
			.add(TRContent.CLOAKING_DEVICE)
			.add(TRContent.NANO_HELMET)
			.add(TRContent.NANO_CHESTPLATE)
			.add(TRContent.NANO_LEGGINGS)
			.add(TRContent.NANO_BOOTS)
			.add(TRContent.QUANTUM_HELMET)
			.add(TRContent.QUANTUM_CHESTPLATE)
			.add(TRContent.QUANTUM_LEGGINGS)
			.add(TRContent.QUANTUM_BOOTS)

		tag(ItemTags.MINING_ENCHANTABLE)
			.add(TRContent.OMNI_TOOL)

		tag(ItemTags.MINING_LOOT_ENCHANTABLE)
			.add(TRContent.OMNI_TOOL)

		tag(ItemTags.WEAPON_ENCHANTABLE)
			.add(TRContent.OMNI_TOOL)

		tag(TRConventionalTags.FROGLIGHTS)
			.add(Items.OCHRE_FROGLIGHT)
			.add(Items.VERDANT_FROGLIGHT)
			.add(Items.PEARLESCENT_FROGLIGHT)

		tag(TRContent.ItemTags.TRIM_TEMPLATES)
			.add(Items.WARD_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.SPIRE_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.COAST_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.EYE_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.DUNE_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.WILD_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.RIB_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.TIDE_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.SENTRY_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.VEX_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.SNOUT_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.WAYFINDER_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.SHAPER_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.SILENCE_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.RAISER_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.HOST_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.FLOW_ARMOR_TRIM_SMITHING_TEMPLATE)
			.add(Items.BOLT_ARMOR_TRIM_SMITHING_TEMPLATE)

		tag(ItemTags.HEAD_ARMOR_ENCHANTABLE)
			.add(TRContent.BRONZE_HELMET)
			.add(TRContent.RUBY_HELMET)
			.add(TRContent.SAPPHIRE_HELMET)
			.add(TRContent.PERIDOT_HELMET)
			.add(TRContent.SILVER_HELMET)
			.add(TRContent.STEEL_HELMET)
			.add(TRContent.NANO_HELMET)
			.add(TRContent.QUANTUM_HELMET)

		tag(ItemTags.CHEST_ARMOR_ENCHANTABLE)
			.add(TRContent.BRONZE_CHESTPLATE)
			.add(TRContent.RUBY_CHESTPLATE)
			.add(TRContent.SAPPHIRE_CHESTPLATE)
			.add(TRContent.PERIDOT_CHESTPLATE)
			.add(TRContent.SILVER_CHESTPLATE)
			.add(TRContent.STEEL_CHESTPLATE)
			.add(TRContent.NANO_CHESTPLATE)
			.add(TRContent.QUANTUM_CHESTPLATE)

		tag(ItemTags.LEG_ARMOR_ENCHANTABLE)
			.add(TRContent.BRONZE_LEGGINGS)
			.add(TRContent.RUBY_LEGGINGS)
			.add(TRContent.SAPPHIRE_LEGGINGS)
			.add(TRContent.PERIDOT_LEGGINGS)
			.add(TRContent.SILVER_LEGGINGS)
			.add(TRContent.STEEL_LEGGINGS)
			.add(TRContent.NANO_LEGGINGS)
			.add(TRContent.QUANTUM_LEGGINGS)

		tag(ItemTags.FOOT_ARMOR_ENCHANTABLE)
			.add(TRContent.BRONZE_BOOTS)
			.add(TRContent.RUBY_BOOTS)
			.add(TRContent.SAPPHIRE_BOOTS)
			.add(TRContent.PERIDOT_BOOTS)
			.add(TRContent.SILVER_BOOTS)
			.add(TRContent.STEEL_BOOTS)
			.add(TRContent.NANO_BOOTS)
			.add(TRContent.QUANTUM_BOOTS)
	}
}
