/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2026 TeamReborn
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

package reborncore.api.transfer;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public record FluidVariant(Fluid fluid, DataComponentPatch components) {
	private static final FluidVariant BLANK = new FluidVariant(Fluids.EMPTY, DataComponentPatch.EMPTY);

	public static final Codec<FluidVariant> CODEC = RecordCodecBuilder.create(instance -> instance.group(
		BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(FluidVariant::fluid),
		DataComponentPatch.CODEC.optionalFieldOf("components", DataComponentPatch.EMPTY).forGetter(FluidVariant::components)
	).apply(instance, FluidVariant::of));
	public static final StreamCodec<RegistryFriendlyByteBuf, FluidVariant> PACKET_CODEC = StreamCodec.composite(
		ByteBufCodecs.registry(Registries.FLUID), FluidVariant::fluid,
		DataComponentPatch.STREAM_CODEC, FluidVariant::components,
		FluidVariant::of
	);

	public static FluidVariant blank() {
		return BLANK;
	}

	public static FluidVariant of(Fluid fluid) {
		return of(fluid, DataComponentPatch.EMPTY);
	}

	public static FluidVariant of(Fluid fluid, DataComponentPatch components) {
		return fluid == Fluids.EMPTY ? BLANK : new FluidVariant(fluid, components);
	}

	public static FluidVariant of(FluidStack stack) {
		return stack.isEmpty() ? BLANK : new FluidVariant(stack.getFluid(), stack.getComponentsPatch());
	}

	public FluidStack toStack(int amount) {
		return isBlank() ? FluidStack.EMPTY : new FluidStack(fluid.builtInRegistryHolder(), amount, components);
	}

	public Fluid getFluid() {
		return fluid;
	}

	public boolean isBlank() {
		return fluid == Fluids.EMPTY;
	}
}
