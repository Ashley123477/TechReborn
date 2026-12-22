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

package techreborn.client.compat.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.helpers.IJeiHelpers;
import mezz.jei.api.registration.*;
import mezz.jei.api.runtime.IJeiRuntime;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeManager;
import reborncore.client.gui.GuiBase;
import techreborn.client.compat.jei.gui.handler.GuiBaseExtraAreaHandler;
import techreborn.client.compat.jei.gui.render.RecipeClickAreaRenderable;
import techreborn.client.compat.jei.recipe.category.*;
import techreborn.client.compat.jei.recipe.transfer.BuiltScreenHandlerTransferInfo;
import techreborn.client.compat.jei.subtype.EnergyItemSubtypeInterpreter;
import techreborn.client.compat.jei.subtype.FluidItemSubtypeInterpreter;
import techreborn.client.gui.*;
import techreborn.init.ModRecipes;
import techreborn.init.TRContent;
import techreborn.recipe.recipes.*;

import java.util.stream.IntStream;

import static techreborn.client.compat.jei.JEIRecipeTypes.*;

@JeiPlugin
public class JEIPlugin implements IModPlugin {
	public static final ResourceLocation UID = ResourceLocation.parse("techreborn:techreborn");

	public static IJeiHelpers jeiHelpers;
	public static IJeiRuntime jeiRuntime;

	@Override
	public ResourceLocation getPluginUid() {
		return UID;
	}

	@Override
	public void registerItemSubtypes(ISubtypeRegistration registration) {
		registration.registerSubtypeInterpreter(TRContent.CELL, new FluidItemSubtypeInterpreter());

		EnergyItemSubtypeInterpreter energy = new EnergyItemSubtypeInterpreter();
		registration.registerSubtypeInterpreter(TRContent.QUANTUM_HELMET, energy);
		registration.registerSubtypeInterpreter(TRContent.QUANTUM_CHESTPLATE, energy);
		registration.registerSubtypeInterpreter(TRContent.QUANTUM_LEGGINGS, energy);
		registration.registerSubtypeInterpreter(TRContent.QUANTUM_BOOTS, energy);
		registration.registerSubtypeInterpreter(TRContent.RED_CELL_BATTERY, energy);
		registration.registerSubtypeInterpreter(TRContent.LITHIUM_ION_BATTERY, energy);
		registration.registerSubtypeInterpreter(TRContent.LITHIUM_ION_BATPACK, energy);
		registration.registerSubtypeInterpreter(TRContent.ENERGY_CRYSTAL, energy);
		registration.registerSubtypeInterpreter(TRContent.LAPOTRON_CRYSTAL, energy);
		registration.registerSubtypeInterpreter(TRContent.LAPOTRONIC_ORB, energy);
		registration.registerSubtypeInterpreter(TRContent.LAPOTRONIC_ORBPACK, energy);
		registration.registerSubtypeInterpreter(TRContent.BASIC_DRILL, energy);
		registration.registerSubtypeInterpreter(TRContent.BASIC_CHAINSAW, energy);
		registration.registerSubtypeInterpreter(TRContent.BASIC_JACKHAMMER, energy);
		registration.registerSubtypeInterpreter(TRContent.ELECTRIC_TREE_TAP, energy);
		registration.registerSubtypeInterpreter(TRContent.ADVANCED_DRILL, energy);
		registration.registerSubtypeInterpreter(TRContent.ADVANCED_CHAINSAW, energy);
		registration.registerSubtypeInterpreter(TRContent.ADVANCED_JACKHAMMER, energy);
		registration.registerSubtypeInterpreter(TRContent.ROCK_CUTTER, energy);
		registration.registerSubtypeInterpreter(TRContent.INDUSTRIAL_DRILL, energy);
		registration.registerSubtypeInterpreter(TRContent.INDUSTRIAL_CHAINSAW, energy);
		registration.registerSubtypeInterpreter(TRContent.INDUSTRIAL_JACKHAMMER, energy);
		registration.registerSubtypeInterpreter(TRContent.NANOSABER, energy);
		registration.registerSubtypeInterpreter(TRContent.OMNI_TOOL, energy);
		registration.registerSubtypeInterpreter(TRContent.CLOAKING_DEVICE, energy);
	}

	@Override
	public void registerCategories(IRecipeCategoryRegistration registration) {
		jeiHelpers = registration.getJeiHelpers();

		registration.addRecipeCategories(new TwoItemToItemCenterRecipeCategory<>(ALLOY_SMELTER));
		registration.addRecipeCategories(new TwoItemToItemRecipeCategory<>(ASSEMBLING_MACHINE));
		registration.addRecipeCategories(new TwoItemToTwoItemRecipeCategory<>(BLAST_FURNACE));
		registration.addRecipeCategories(new TwoItemToFourItemCircleRecipeCategory<>(CENTRIFUGE));
		registration.addRecipeCategories(new TwoItemToItemCenterRecipeCategory<>(CHEMICAL_REACTOR));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(COMPRESSOR));
		registration.addRecipeCategories(new TwoItemToThreeItemRecipeCategory<>(DISTILLATION_TOWER));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(EXTRACTOR));
		registration.addRecipeCategories(new ItemToFluidRecipeCategory<>(FLUID_REPLICATOR));
		registration.addRecipeCategories(new FusionReactorRecipeCategory(FUSION_REACTOR));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(GRINDER));
		registration.addRecipeCategories(new TwoItemToTwoItemRecipeCategory<>(IMPLOSION_COMPRESSOR));
		registration.addRecipeCategories(new TwoItemToFourItemRecipeCategory<>(INDUSTRIAL_ELECTROLYZER));
		registration.addRecipeCategories(new ItemFluidToFourItemRecipeCategory<>(INDUSTRIAL_GRINDER));
		registration.addRecipeCategories(new ItemFluidToThreeItemRecipeCategory<>(INDUSTRIAL_SAWMILL));
		registration.addRecipeCategories(new RollingMachineRecipeCategory(ROLLING_MACHINE));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(SCRAPBOX));
		registration.addRecipeCategories(new TwoItemToItemCenterRecipeCategory<>(SOLID_CANNING_MACHINE));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(VACUUM_FREEZER));
		registration.addRecipeCategories(new ItemToItemRecipeCategory<>(WIRE_MILL));

		registration.addRecipeCategories(new FluidGeneratorRecipeCategory(THERMAL_GENERATOR));
		registration.addRecipeCategories(new FluidGeneratorRecipeCategory(GAS_GENERATOR, Component.translatable("techreborn:gas_turbine")));
		registration.addRecipeCategories(new FluidGeneratorRecipeCategory(DIESEL_GENERATOR));
		registration.addRecipeCategories(new FluidGeneratorRecipeCategory(SEMI_FLUID_GENERATOR));
		registration.addRecipeCategories(new FluidGeneratorRecipeCategory(PLASMA_GENERATOR));
	}

	@Override
	public void registerRecipes(IRecipeRegistration registration) {
		final RecipeManager recipes = Minecraft.getInstance().level.getRecipeManager();

		registration.addRecipes(ALLOY_SMELTER, recipes.getAllRecipesFor(ModRecipes.ALLOY_SMELTER));
		registration.addRecipes(ASSEMBLING_MACHINE, recipes.getAllRecipesFor(ModRecipes.ASSEMBLING_MACHINE));
		registration.addRecipes(BLAST_FURNACE, recipes.getAllRecipesFor(ModRecipes.BLAST_FURNACE));
		registration.addRecipes(CENTRIFUGE, recipes.getAllRecipesFor(ModRecipes.CENTRIFUGE));
		registration.addRecipes(CHEMICAL_REACTOR, recipes.getAllRecipesFor(ModRecipes.CHEMICAL_REACTOR));
		registration.addRecipes(COMPRESSOR, recipes.getAllRecipesFor(ModRecipes.COMPRESSOR));
		registration.addRecipes(DISTILLATION_TOWER, recipes.getAllRecipesFor(ModRecipes.DISTILLATION_TOWER));
		registration.addRecipes(EXTRACTOR, recipes.getAllRecipesFor(ModRecipes.EXTRACTOR));
		registration.addRecipes(FLUID_REPLICATOR, recipes.getAllRecipesFor(ModRecipes.FLUID_REPLICATOR));
		registration.addRecipes(FUSION_REACTOR, recipes.getAllRecipesFor(ModRecipes.FUSION_REACTOR));
		registration.addRecipes(GRINDER, recipes.getAllRecipesFor(ModRecipes.GRINDER));
		registration.addRecipes(IMPLOSION_COMPRESSOR, recipes.getAllRecipesFor(ModRecipes.IMPLOSION_COMPRESSOR));
		registration.addRecipes(INDUSTRIAL_ELECTROLYZER, recipes.getAllRecipesFor(ModRecipes.INDUSTRIAL_ELECTROLYZER));
		registration.addRecipes(INDUSTRIAL_GRINDER, recipes.getAllRecipesFor(ModRecipes.INDUSTRIAL_GRINDER));
		registration.addRecipes(INDUSTRIAL_SAWMILL, recipes.getAllRecipesFor(ModRecipes.INDUSTRIAL_SAWMILL));
		registration.addRecipes(ROLLING_MACHINE, recipes.getAllRecipesFor(ModRecipes.ROLLING_MACHINE));
		registration.addRecipes(SCRAPBOX, recipes.getAllRecipesFor(ModRecipes.SCRAPBOX));
		registration.addRecipes(SOLID_CANNING_MACHINE, recipes.getAllRecipesFor(ModRecipes.SOLID_CANNING_MACHINE));
		registration.addRecipes(VACUUM_FREEZER, recipes.getAllRecipesFor(ModRecipes.VACUUM_FREEZER));
		registration.addRecipes(WIRE_MILL, recipes.getAllRecipesFor(ModRecipes.WIRE_MILL));

		registration.addRecipes(THERMAL_GENERATOR, recipes.getAllRecipesFor(ModRecipes.THERMAL_GENERATOR));
		registration.addRecipes(GAS_GENERATOR, recipes.getAllRecipesFor(ModRecipes.GAS_GENERATOR));
		registration.addRecipes(DIESEL_GENERATOR, recipes.getAllRecipesFor(ModRecipes.DIESEL_GENERATOR));
		registration.addRecipes(SEMI_FLUID_GENERATOR, recipes.getAllRecipesFor(ModRecipes.SEMI_FLUID_GENERATOR));
		registration.addRecipes(PLASMA_GENERATOR, recipes.getAllRecipesFor(ModRecipes.PLASMA_GENERATOR));
	}

	@Override
	public void registerRecipeTransferHandlers(IRecipeTransferRegistration registration) {
		registration.addRecipeTransferHandler(new BuiltScreenHandlerTransferInfo<>("rollingmachine", ROLLING_MACHINE, IntStream.range(0, 9)));
		registration.addRecipeTransferHandler(new BuiltScreenHandlerTransferInfo<>("autocraftingtable", RecipeTypes.CRAFTING, IntStream.range(0, 9)));
	}

	@Override
	public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
		registration.addRecipeCatalyst(TRContent.Machine.IRON_ALLOY_FURNACE, ALLOY_SMELTER);
		registration.addRecipeCatalyst(TRContent.Machine.IRON_ALLOY_FURNACE, RecipeTypes.FUELING);
		registration.addRecipeCatalyst(TRContent.Machine.ALLOY_SMELTER, ALLOY_SMELTER);
		registration.addRecipeCatalyst(TRContent.Machine.ASSEMBLY_MACHINE, ASSEMBLING_MACHINE);
		registration.addRecipeCatalyst(TRContent.Machine.INDUSTRIAL_BLAST_FURNACE, BLAST_FURNACE);
		registration.addRecipeCatalyst(TRContent.Machine.INDUSTRIAL_CENTRIFUGE, CENTRIFUGE);
		registration.addRecipeCatalyst(TRContent.Machine.CHEMICAL_REACTOR, CHEMICAL_REACTOR);
		registration.addRecipeCatalyst(TRContent.Machine.COMPRESSOR, COMPRESSOR);
		registration.addRecipeCatalyst(TRContent.Machine.DISTILLATION_TOWER, DISTILLATION_TOWER);
		registration.addRecipeCatalyst(TRContent.Machine.EXTRACTOR, EXTRACTOR);
		registration.addRecipeCatalyst(TRContent.Machine.FLUID_REPLICATOR, FLUID_REPLICATOR);
		registration.addRecipeCatalyst(TRContent.Machine.FUSION_CONTROL_COMPUTER, FUSION_REACTOR);
		registration.addRecipeCatalyst(TRContent.Machine.GRINDER, GRINDER);
		registration.addRecipeCatalyst(TRContent.Machine.IMPLOSION_COMPRESSOR, IMPLOSION_COMPRESSOR);
		registration.addRecipeCatalyst(TRContent.Machine.INDUSTRIAL_ELECTROLYZER, INDUSTRIAL_ELECTROLYZER);
		registration.addRecipeCatalyst(TRContent.Machine.INDUSTRIAL_GRINDER, INDUSTRIAL_GRINDER);
		registration.addRecipeCatalyst(TRContent.Machine.INDUSTRIAL_SAWMILL, INDUSTRIAL_SAWMILL);
		registration.addRecipeCatalyst(TRContent.Machine.ROLLING_MACHINE, ROLLING_MACHINE);
		registration.addRecipeCatalyst(TRContent.SCRAP_BOX, SCRAPBOX);
		registration.addRecipeCatalyst(TRContent.Machine.SCRAPBOXINATOR, SCRAPBOX);
		registration.addRecipeCatalyst(TRContent.Machine.SOLID_CANNING_MACHINE, SOLID_CANNING_MACHINE);
		registration.addRecipeCatalyst(TRContent.Machine.VACUUM_FREEZER, VACUUM_FREEZER);
		registration.addRecipeCatalyst(TRContent.Machine.WIRE_MILL, WIRE_MILL);

		registration.addRecipeCatalyst(TRContent.Machine.THERMAL_GENERATOR, THERMAL_GENERATOR);
		registration.addRecipeCatalyst(TRContent.Machine.GAS_TURBINE, GAS_GENERATOR);
		registration.addRecipeCatalyst(TRContent.Machine.DIESEL_GENERATOR, DIESEL_GENERATOR);
		registration.addRecipeCatalyst(TRContent.Machine.SEMI_FLUID_GENERATOR, SEMI_FLUID_GENERATOR);
		registration.addRecipeCatalyst(TRContent.Machine.PLASMA_GENERATOR, PLASMA_GENERATOR);

		registration.addRecipeCatalyst(TRContent.Machine.AUTO_CRAFTING_TABLE, RecipeTypes.CRAFTING);
		registration.addRecipeCatalyst(TRContent.Machine.IRON_FURNACE, RecipeTypes.SMELTING);
		registration.addRecipeCatalyst(TRContent.Machine.IRON_FURNACE, RecipeTypes.FUELING);
		registration.addRecipeCatalyst(TRContent.Machine.ELECTRIC_FURNACE, RecipeTypes.SMELTING);

		registration.addRecipeCatalyst(TRContent.Machine.SOLID_FUEL_GENERATOR, RecipeTypes.FUELING);
	}

	@Override
	public void registerGuiHandlers(IGuiHandlerRegistration registration) {
		registration.addRecipeClickArea(GuiAlloyFurnace.class, 158, 5, 12, 12, ALLOY_SMELTER, RecipeTypes.FUELING);
		registration.addRecipeClickArea(GuiAlloySmelter.class, 158, 5, 12, 12, ALLOY_SMELTER);
		registration.addRecipeClickArea(GuiAssemblingMachine.class, 158, 5, 12, 12, ASSEMBLING_MACHINE);
		registration.addRecipeClickArea(GuiBlastFurnace.class, 158, 5, 12, 12, BLAST_FURNACE);
		registration.addRecipeClickArea(GuiCentrifuge.class, 158, 5, 12, 12, CENTRIFUGE);
		registration.addRecipeClickArea(GuiChemicalReactor.class, 158, 5, 12, 12, CHEMICAL_REACTOR);
		registration.addRecipeClickArea(GuiCompressor.class, 158, 5, 12, 12, COMPRESSOR);
		registration.addRecipeClickArea(GuiDistillationTower.class, 158, 5, 12, 12, DISTILLATION_TOWER);
		registration.addRecipeClickArea(GuiExtractor.class, 158, 5, 12, 12, EXTRACTOR);
		registration.addRecipeClickArea(GuiFluidReplicator.class, 158, 5, 12, 12, FLUID_REPLICATOR);
		registration.addRecipeClickArea(GuiFusionReactor.class, 158, 5, 12, 12, FUSION_REACTOR);
		registration.addRecipeClickArea(GuiGrinder.class, 158, 5, 12, 12, GRINDER);
		registration.addRecipeClickArea(GuiImplosionCompressor.class, 158, 5, 12, 12, IMPLOSION_COMPRESSOR);
		registration.addRecipeClickArea(GuiIndustrialElectrolyzer.class, 158, 5, 12, 12, INDUSTRIAL_ELECTROLYZER);
		registration.addRecipeClickArea(GuiIndustrialGrinder.class, 158, 5, 12, 12, INDUSTRIAL_GRINDER);
		registration.addRecipeClickArea(GuiIndustrialSawmill.class, 158, 5, 12, 12, INDUSTRIAL_SAWMILL);
		registration.addRecipeClickArea(GuiRollingMachine.class, 158, 5, 12, 12, ROLLING_MACHINE);
		registration.addRecipeClickArea(GuiScrapboxinator.class, 158, 5, 12, 12, SCRAPBOX);
		registration.addRecipeClickArea(GuiSolidCanningMachine.class, 158, 5, 12, 12, SOLID_CANNING_MACHINE);
		registration.addRecipeClickArea(GuiVacuumFreezer.class, 158, 5, 12, 12, VACUUM_FREEZER);
		registration.addRecipeClickArea(GuiWireMill.class, 158, 5, 12, 12, WIRE_MILL);

		registration.addRecipeClickArea(GuiThermalGenerator.class, 158, 5, 12, 12, THERMAL_GENERATOR);
		registration.addRecipeClickArea(GuiGasTurbine.class, 158, 5, 12, 12, GAS_GENERATOR);
		registration.addRecipeClickArea(GuiDieselGenerator.class, 158, 5, 12, 12, DIESEL_GENERATOR);
		registration.addRecipeClickArea(GuiSemifluidGenerator.class, 158, 5, 12, 12, SEMI_FLUID_GENERATOR);
		registration.addRecipeClickArea(GuiPlasmaGenerator.class, 158, 5, 12, 12, PLASMA_GENERATOR);

		registration.addRecipeClickArea(GuiAutoCrafting.class, 158, 18, 12, 12, RecipeTypes.CRAFTING);
		registration.addRecipeClickArea(GuiIronFurnace.class, 158, 5, 12, 12, RecipeTypes.SMELTING, RecipeTypes.FUELING);
		registration.addRecipeClickArea(GuiElectricFurnace.class, 158, 5, 12, 12, RecipeTypes.SMELTING);

		registration.addRecipeClickArea(GuiGenerator.class, 158, 5, 12, 12, RecipeTypes.FUELING);

		registration.addGenericGuiContainerHandler(GuiBase.class, new GuiBaseExtraAreaHandler());

		RecipeClickAreaRenderable.clearEntries();

		RecipeClickAreaRenderable.addEntry(GuiAlloyFurnace.class);
		RecipeClickAreaRenderable.addEntry(GuiAlloySmelter.class);
		RecipeClickAreaRenderable.addEntry(GuiAssemblingMachine.class);
		RecipeClickAreaRenderable.addEntry(GuiBlastFurnace.class);
		RecipeClickAreaRenderable.addEntry(GuiCentrifuge.class);
		RecipeClickAreaRenderable.addEntry(GuiChemicalReactor.class);
		RecipeClickAreaRenderable.addEntry(GuiCompressor.class);
		RecipeClickAreaRenderable.addEntry(GuiDistillationTower.class);
		RecipeClickAreaRenderable.addEntry(GuiExtractor.class);
		RecipeClickAreaRenderable.addEntry(GuiFluidReplicator.class);
		RecipeClickAreaRenderable.addEntry(GuiFusionReactor.class);
		RecipeClickAreaRenderable.addEntry(GuiGrinder.class);
		RecipeClickAreaRenderable.addEntry(GuiImplosionCompressor.class);
		RecipeClickAreaRenderable.addEntry(GuiIndustrialElectrolyzer.class);
		RecipeClickAreaRenderable.addEntry(GuiIndustrialGrinder.class);
		RecipeClickAreaRenderable.addEntry(GuiIndustrialSawmill.class);
		RecipeClickAreaRenderable.addEntry(GuiRollingMachine.class);
		RecipeClickAreaRenderable.addEntry(GuiScrapboxinator.class);
		RecipeClickAreaRenderable.addEntry(GuiSolidCanningMachine.class);
		RecipeClickAreaRenderable.addEntry(GuiVacuumFreezer.class);
		RecipeClickAreaRenderable.addEntry(GuiWireMill.class);

		RecipeClickAreaRenderable.addEntry(GuiThermalGenerator.class);
		RecipeClickAreaRenderable.addEntry(GuiGasTurbine.class);
		RecipeClickAreaRenderable.addEntry(GuiDieselGenerator.class);
		RecipeClickAreaRenderable.addEntry(GuiSemifluidGenerator.class);
		RecipeClickAreaRenderable.addEntry(GuiPlasmaGenerator.class);

		RecipeClickAreaRenderable.addEntry(GuiAutoCrafting.class, 158, 18);
		RecipeClickAreaRenderable.addEntry(GuiIronFurnace.class);
		RecipeClickAreaRenderable.addEntry(GuiElectricFurnace.class);

		RecipeClickAreaRenderable.addEntry(GuiGenerator.class);
	}

	@Override
	public void onRuntimeAvailable(IJeiRuntime jeiRuntime) {
		JEIPlugin.jeiRuntime = jeiRuntime;
	}
}
