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

package techreborn.datagen

import net.minecraft.core.RegistrySetBuilder
import net.minecraft.core.registries.Registries
import net.minecraft.data.advancements.AdvancementProvider
import net.minecraft.data.loot.LootTableProvider
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets
import net.neoforged.bus.api.IEventBus
import net.neoforged.bus.api.SubscribeEvent
import net.neoforged.fml.common.Mod
import net.neoforged.neoforge.data.event.GatherDataEvent
import net.neoforged.neoforge.registries.RegisterEvent
import techreborn.TechReborn
import techreborn.datagen.advancement.TRAdvancementProvider
import techreborn.datagen.compat.Ae2
import techreborn.datagen.loottables.BlockLootTableProvider
import techreborn.datagen.models.ModelProvider
import techreborn.datagen.recipes.crafting.CraftingRecipesProvider
import techreborn.datagen.recipes.machine.alloy_smelter.AlloySmelterRecipesProvider
import techreborn.datagen.recipes.machine.assembling_machine.AssemblingMachineRecipesProvider
import techreborn.datagen.recipes.machine.blast_furnace.BlastFurnaceRecipesProvider
import techreborn.datagen.recipes.machine.centrifuge.CentrifugeRecipesProvider
import techreborn.datagen.recipes.machine.chemical_reactor.ChemicalReactorRecipesProvider
import techreborn.datagen.recipes.machine.compressor.CompressorRecipesProvider
import techreborn.datagen.recipes.machine.distillation_tower.DistillationTowerRecipesProvider
import techreborn.datagen.recipes.machine.extractor.ExtractorRecipesProvider
import techreborn.datagen.recipes.machine.fluid_generator.FluidGeneratorRecipeProvider
import techreborn.datagen.recipes.machine.fluid_replicator.FluidReplicatorRecipesProvider
import techreborn.datagen.recipes.machine.fusion_reactor.FusionReactorRecipesProvider
import techreborn.datagen.recipes.machine.grinder.GrinderRecipesProvider
import techreborn.datagen.recipes.machine.implosion_compressor.ImplosionCompressorRecipesProvider
import techreborn.datagen.recipes.machine.industrial_electrolyzer.IndustrialElectrolyzerRecipesProvider
import techreborn.datagen.recipes.machine.industrial_grinder.IndustrialGrinderRecipesProvider
import techreborn.datagen.recipes.machine.industrial_sawmill.IndustrialSawmillRecipesProvider
import techreborn.datagen.recipes.machine.recycler.RecyclerRecipesProvider
import techreborn.datagen.recipes.machine.rolling_machine.RollingMachineRecipesProvider
import techreborn.datagen.recipes.machine.scrapbox.ScrapboxRecipesProvider
import techreborn.datagen.recipes.machine.solid_canning_machine.SolidCanningMachineRecipesProvider
import techreborn.datagen.recipes.machine.vacuum_freezer.VacuumFreezerRecipesProvider
import techreborn.datagen.recipes.machine.wire_mill.WireMillRecipesProvider
import techreborn.datagen.recipes.smelting.SmeltingRecipesProvider
import techreborn.datagen.tags.TRBlockTagProvider
import techreborn.datagen.tags.TRItemTagProvider
import techreborn.datagen.tags.TRPointOfInterestTagProvider
import techreborn.datagen.dynamic.TRDynamicContent
import techreborn.datagen.dynamic.TRDynamicProvider

@Mod("techreborn_datagen")
class TechRebornDataGen {
	TechRebornDataGen(IEventBus modBus) {
		modBus.register(this)
	}

	@SubscribeEvent
	void onRegister(RegisterEvent event) {
		if (event.getRegistryKey() == Registries.ITEM) {
			Ae2.setup()
		}
	}

	@SubscribeEvent
	void onInitializeDataGenerator(GatherDataEvent.Client event) {
		def add = { GatherDataEvent.DataProviderFromOutputLookup factory ->
			event.createProvider factory
		}

		add TRItemTagProvider::new
		add TRPointOfInterestTagProvider::new

		add TRBlockTagProvider::new
		// tags before all else, very important!!
		add SmeltingRecipesProvider::new
		add CraftingRecipesProvider::new

		add GrinderRecipesProvider::new
		add CompressorRecipesProvider::new
		add ExtractorRecipesProvider::new
		add FluidReplicatorRecipesProvider::new
		add ChemicalReactorRecipesProvider::new
		add AssemblingMachineRecipesProvider::new
		add BlastFurnaceRecipesProvider::new
		add CentrifugeRecipesProvider::new
		add IndustrialGrinderRecipesProvider::new
		add IndustrialSawmillRecipesProvider::new
		add ImplosionCompressorRecipesProvider::new
		add IndustrialElectrolyzerRecipesProvider::new
		add AlloySmelterRecipesProvider::new
		add RecyclerRecipesProvider::new
		add ScrapboxRecipesProvider::new
		add SolidCanningMachineRecipesProvider::new
		add VacuumFreezerRecipesProvider::new
		add WireMillRecipesProvider::new
		add RollingMachineRecipesProvider::new
		add DistillationTowerRecipesProvider::new
		add FusionReactorRecipesProvider::new
		add FluidGeneratorRecipeProvider::new

		event.createProvider { output -> new ModelProvider(output) }

		event.createProvider { output -> new LootTableProvider(output, Set.of(), [new LootTableProvider.SubProviderEntry({ lookup -> new BlockLootTableProvider(lookup) }, LootContextParamSets.BLOCK)], event.getLookupProvider()) }

		def registryBuilder = new RegistrySetBuilder()
		buildRegistry(registryBuilder)
		event.createProvider { output -> new TRDynamicProvider(output, event.getLookupProvider(), registryBuilder) }

		event.createProvider { output -> new AdvancementProvider(output, event.getLookupProvider(), [new TRAdvancementProvider()]) }
	}

	String getEffectiveModId() {
		return TechReborn.MOD_ID
	}

	void buildRegistry(RegistrySetBuilder registryBuilder) {
		registryBuilder.add(Registries.DAMAGE_TYPE, TRDynamicContent::damageTypes)
		registryBuilder.add(Registries.CONFIGURED_FEATURE, TRDynamicContent::configuredFeatures)
		registryBuilder.add(Registries.PLACED_FEATURE, TRDynamicContent::placedFeatures)
	}
}