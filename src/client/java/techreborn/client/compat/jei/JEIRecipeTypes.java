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

import mezz.jei.api.recipe.types.IRecipeHolderType;
import reborncore.common.crafting.RebornRecipe;
import techreborn.init.ModRecipes;
import techreborn.recipe.recipes.*;

// JEI loads this before our items are registered
public class JEIRecipeTypes {
	public static final IRecipeHolderType<RebornRecipe> ALLOY_SMELTER = IRecipeHolderType.create(ModRecipes.ALLOY_SMELTER);
	public static final IRecipeHolderType<AssemblingMachineRecipe> ASSEMBLING_MACHINE = IRecipeHolderType.create(ModRecipes.ASSEMBLING_MACHINE);
	public static final IRecipeHolderType<BlastFurnaceRecipe> BLAST_FURNACE = IRecipeHolderType.create(ModRecipes.BLAST_FURNACE);
	public static final IRecipeHolderType<CentrifugeRecipe> CENTRIFUGE = IRecipeHolderType.create(ModRecipes.CENTRIFUGE);
	public static final IRecipeHolderType<RebornRecipe> CHEMICAL_REACTOR = IRecipeHolderType.create(ModRecipes.CHEMICAL_REACTOR);
	public static final IRecipeHolderType<RebornRecipe> COMPRESSOR = IRecipeHolderType.create(ModRecipes.COMPRESSOR);
	public static final IRecipeHolderType<RebornRecipe> DISTILLATION_TOWER = IRecipeHolderType.create(ModRecipes.DISTILLATION_TOWER);
	public static final IRecipeHolderType<RebornRecipe> EXTRACTOR = IRecipeHolderType.create(ModRecipes.EXTRACTOR);
	public static final IRecipeHolderType<FluidReplicatorRecipe> FLUID_REPLICATOR = IRecipeHolderType.create(ModRecipes.FLUID_REPLICATOR);
	public static final IRecipeHolderType<FusionReactorRecipe> FUSION_REACTOR = IRecipeHolderType.create(ModRecipes.FUSION_REACTOR);
	public static final IRecipeHolderType<RebornRecipe> GRINDER = IRecipeHolderType.create(ModRecipes.GRINDER);
	public static final IRecipeHolderType<RebornRecipe> IMPLOSION_COMPRESSOR = IRecipeHolderType.create(ModRecipes.IMPLOSION_COMPRESSOR);
	public static final IRecipeHolderType<RebornRecipe> INDUSTRIAL_ELECTROLYZER = IRecipeHolderType.create(ModRecipes.INDUSTRIAL_ELECTROLYZER);
	public static final IRecipeHolderType<IndustrialGrinderRecipe> INDUSTRIAL_GRINDER = IRecipeHolderType.create(ModRecipes.INDUSTRIAL_GRINDER);
	public static final IRecipeHolderType<IndustrialSawmillRecipe> INDUSTRIAL_SAWMILL = IRecipeHolderType.create(ModRecipes.INDUSTRIAL_SAWMILL);
	public static final IRecipeHolderType<RollingMachineRecipe> ROLLING_MACHINE = IRecipeHolderType.create(ModRecipes.ROLLING_MACHINE);
	public static final IRecipeHolderType<ScrapBoxRecipe> SCRAPBOX = IRecipeHolderType.create(ModRecipes.SCRAPBOX);
	public static final IRecipeHolderType<RebornRecipe> SOLID_CANNING_MACHINE = IRecipeHolderType.create(ModRecipes.SOLID_CANNING_MACHINE);
	public static final IRecipeHolderType<RebornRecipe> VACUUM_FREEZER = IRecipeHolderType.create(ModRecipes.VACUUM_FREEZER);
	public static final IRecipeHolderType<RebornRecipe> WIRE_MILL = IRecipeHolderType.create(ModRecipes.WIRE_MILL);

	public static final IRecipeHolderType<FluidGeneratorRecipe> THERMAL_GENERATOR = IRecipeHolderType.create(ModRecipes.THERMAL_GENERATOR);
	public static final IRecipeHolderType<FluidGeneratorRecipe> GAS_GENERATOR = IRecipeHolderType.create(ModRecipes.GAS_GENERATOR);
	public static final IRecipeHolderType<FluidGeneratorRecipe> DIESEL_GENERATOR = IRecipeHolderType.create(ModRecipes.DIESEL_GENERATOR);
	public static final IRecipeHolderType<FluidGeneratorRecipe> SEMI_FLUID_GENERATOR = IRecipeHolderType.create(ModRecipes.SEMI_FLUID_GENERATOR);
	public static final IRecipeHolderType<FluidGeneratorRecipe> PLASMA_GENERATOR = IRecipeHolderType.create(ModRecipes.PLASMA_GENERATOR);
}
