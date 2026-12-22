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

import mezz.jei.api.recipe.RecipeType;
import net.minecraft.world.item.crafting.RecipeHolder;
import reborncore.common.crafting.RebornRecipe;
import techreborn.init.ModRecipes;
import techreborn.recipe.recipes.*;

// JEI loads this before our items are registered
public class JEIRecipeTypes {
	public static final RecipeType<RecipeHolder<RebornRecipe>> ALLOY_SMELTER = RecipeType.createFromVanilla(ModRecipes.ALLOY_SMELTER);
	public static final RecipeType<RecipeHolder<AssemblingMachineRecipe>> ASSEMBLING_MACHINE = RecipeType.createFromVanilla(ModRecipes.ASSEMBLING_MACHINE);
	public static final RecipeType<RecipeHolder<BlastFurnaceRecipe>> BLAST_FURNACE = RecipeType.createFromVanilla(ModRecipes.BLAST_FURNACE);
	public static final RecipeType<RecipeHolder<CentrifugeRecipe>> CENTRIFUGE = RecipeType.createFromVanilla(ModRecipes.CENTRIFUGE);
	public static final RecipeType<RecipeHolder<RebornRecipe>> CHEMICAL_REACTOR = RecipeType.createFromVanilla(ModRecipes.CHEMICAL_REACTOR);
	public static final RecipeType<RecipeHolder<RebornRecipe>> COMPRESSOR = RecipeType.createFromVanilla(ModRecipes.COMPRESSOR);
	public static final RecipeType<RecipeHolder<RebornRecipe>> DISTILLATION_TOWER = RecipeType.createFromVanilla(ModRecipes.DISTILLATION_TOWER);
	public static final RecipeType<RecipeHolder<RebornRecipe>> EXTRACTOR = RecipeType.createFromVanilla(ModRecipes.EXTRACTOR);
	public static final RecipeType<RecipeHolder<FluidReplicatorRecipe>> FLUID_REPLICATOR = RecipeType.createFromVanilla(ModRecipes.FLUID_REPLICATOR);
	public static final RecipeType<RecipeHolder<FusionReactorRecipe>> FUSION_REACTOR = RecipeType.createFromVanilla(ModRecipes.FUSION_REACTOR);
	public static final RecipeType<RecipeHolder<RebornRecipe>> GRINDER = RecipeType.createFromVanilla(ModRecipes.GRINDER);
	public static final RecipeType<RecipeHolder<RebornRecipe>> IMPLOSION_COMPRESSOR = RecipeType.createFromVanilla(ModRecipes.IMPLOSION_COMPRESSOR);
	public static final RecipeType<RecipeHolder<RebornRecipe>> INDUSTRIAL_ELECTROLYZER = RecipeType.createFromVanilla(ModRecipes.INDUSTRIAL_ELECTROLYZER);
	public static final RecipeType<RecipeHolder<IndustrialGrinderRecipe>> INDUSTRIAL_GRINDER = RecipeType.createFromVanilla(ModRecipes.INDUSTRIAL_GRINDER);
	public static final RecipeType<RecipeHolder<IndustrialSawmillRecipe>> INDUSTRIAL_SAWMILL = RecipeType.createFromVanilla(ModRecipes.INDUSTRIAL_SAWMILL);
	public static final RecipeType<RecipeHolder<RollingMachineRecipe>> ROLLING_MACHINE = RecipeType.createFromVanilla(ModRecipes.ROLLING_MACHINE);
	public static final RecipeType<RecipeHolder<ScrapBoxRecipe>> SCRAPBOX = RecipeType.createFromVanilla(ModRecipes.SCRAPBOX);
	public static final RecipeType<RecipeHolder<RebornRecipe>> SOLID_CANNING_MACHINE = RecipeType.createFromVanilla(ModRecipes.SOLID_CANNING_MACHINE);
	public static final RecipeType<RecipeHolder<RebornRecipe>> VACUUM_FREEZER = RecipeType.createFromVanilla(ModRecipes.VACUUM_FREEZER);
	public static final RecipeType<RecipeHolder<RebornRecipe>> WIRE_MILL = RecipeType.createFromVanilla(ModRecipes.WIRE_MILL);

	public static final RecipeType<RecipeHolder<FluidGeneratorRecipe>> THERMAL_GENERATOR = RecipeType.createFromVanilla(ModRecipes.THERMAL_GENERATOR);
	public static final RecipeType<RecipeHolder<FluidGeneratorRecipe>> GAS_GENERATOR = RecipeType.createFromVanilla(ModRecipes.GAS_GENERATOR);
	public static final RecipeType<RecipeHolder<FluidGeneratorRecipe>> DIESEL_GENERATOR = RecipeType.createFromVanilla(ModRecipes.DIESEL_GENERATOR);
	public static final RecipeType<RecipeHolder<FluidGeneratorRecipe>> SEMI_FLUID_GENERATOR = RecipeType.createFromVanilla(ModRecipes.SEMI_FLUID_GENERATOR);
	public static final RecipeType<RecipeHolder<FluidGeneratorRecipe>> PLASMA_GENERATOR = RecipeType.createFromVanilla(ModRecipes.PLASMA_GENERATOR);
}
