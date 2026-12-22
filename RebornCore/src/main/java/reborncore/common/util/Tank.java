/*
 * This file is part of RebornCore, licensed under the MIT License (MIT).
 *
 * Copyright (c) 2021 TeamReborn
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

package reborncore.common.util;

import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import org.jspecify.annotations.NonNull;
import reborncore.api.transfer.FluidVariant;
import reborncore.common.fluid.FluidValue;
import reborncore.common.fluid.container.FluidInstance;
import reborncore.common.screen.Syncable;

import java.util.function.UnaryOperator;

public class Tank implements Syncable {
	private final String name;
	private FluidInstance fluidInstance = new FluidInstance();
	private final FluidValue capacity;

	public Tank(String name, FluidValue capacity) {
		this.name = name;
		this.capacity = capacity;
	}

	@NonNull
	public FluidInstance getFluidInstance() {
		return fluidInstance;
	}

	@NonNull
	public Fluid getFluid() {
		return getFluidInstance().fluid();
	}

	public FluidValue getFluidValueCapacity() {
		return capacity;
	}

	public FluidValue getFreeSpace() {
		return getFluidValueCapacity().subtract(getFluidAmount());
	}

	public boolean canFit(Fluid fluid, FluidValue amount) {
		return (isEmpty() || getFluid() == fluid) && getFreeSpace().equalOrMoreThan(amount);
	}

	public boolean isEmpty() {
		return getFluidInstance().isEmpty();
	}

	public boolean isFull() {
		return !getFluidInstance().isEmpty() && getFluidInstance().getAmount().equalOrMoreThan(getFluidValueCapacity());
	}

	public final void write(CompoundTag view, HolderLookup.Provider registries) {
		NbtHelper.store(view, name, FluidInstance.CODEC, fluidInstance, registries);
	}

	public void setFluidAmount(FluidValue amount) {
		if (!fluidInstance.isEmptyFluid()) {
			modifyFluid(fluidInstance -> fluidInstance.withAmount(amount));
		}
	}

	public final void read(CompoundTag view, HolderLookup.Provider registries) {
		NbtHelper.read(view, name, FluidInstance.CODEC, registries).ifPresent(fluid -> {
			// allow reading empty tanks
			setFluid(Fluids.EMPTY);
			fluidInstance = fluid;
		});
	}

	public void setFluid(Fluid f) {
		modifyFluid(fluidInstance -> fluidInstance.withFluid(f));
	}

	@Override
	public void configureSync(Context context) {
		context.sync(FluidInstance.PACKET_CODEC, this::getFluidInstance, this::setFluidInstance);
	}

	public FluidValue getFluidAmount() {
		return getFluidInstance().getAmount();
	}

	public void modifyFluid(UnaryOperator<FluidInstance> operator) {
		setFluidInstance(operator.apply(fluidInstance));
	}

	public void setFluidInstance(FluidInstance fluidInstance) {
		this.fluidInstance = fluidInstance;
	}

	private static void checkNotBlankNotNegative(FluidVariant variant, long amount) {
		if (variant.isBlank() || amount < 0) {
			throw new IllegalArgumentException("Can not move " + amount + " of " + variant);
		}
	}

	public long insert(FluidVariant insertedVariant, long maxAmount, boolean simulate) {
		checkNotBlankNotNegative(insertedVariant, maxAmount);
		FluidVariant currentVariant = getResource();

		if (currentVariant.equals(insertedVariant) || currentVariant.isBlank()) {
			long insertedAmount = Math.min(maxAmount, getCapacity() - getAmount());

			if (insertedAmount > 0 && !simulate) {
				// Just in case.
				if (currentVariant.isBlank()) {
					modifyFluid(fluidInstance -> fluidInstance.withAmount(FluidValue.EMPTY));
				}

				modifyFluid(fluidInstance -> fluidInstance.withFluid(insertedVariant.getFluid()).addAmount(FluidValue.fromRaw(insertedAmount)));
			}

			return insertedAmount;
		}

		return 0;
	}

	public long extract(FluidVariant extractedVariant, long maxAmount, boolean simulate) {
		checkNotBlankNotNegative(extractedVariant, maxAmount);
		FluidVariant currentVariant = getResource();

		if (extractedVariant.equals(currentVariant)) {
			long extractedAmount = Math.min(maxAmount, getAmount());

			if (extractedAmount > 0 && !simulate) {
				modifyFluid(fluidInstance -> fluidInstance.subtractAmount(FluidValue.fromRaw(extractedAmount)));
			}

			return extractedAmount;
		}

		return 0;
	}

	public boolean restore(FluidVariant variant, long amount) {
		checkNotBlankNotNegative(variant, amount);
		FluidVariant currentVariant = getResource();
		if (!currentVariant.isBlank() && !currentVariant.equals(variant)) {
			return false;
		}
		FluidValue current = currentVariant.isBlank() ? FluidValue.EMPTY : getFluidAmount();
		setFluidInstance(new FluidInstance(variant, current.add(FluidValue.fromRaw(amount))));
		return true;
	}

	public boolean isResourceBlank() {
		return getResource().isBlank();
	}

	public FluidVariant getResource() {
		return fluidInstance.fluidVariant();
	}

	@SuppressWarnings({"deprecation"})
	public long getAmount() {
		return fluidInstance.getAmount().getRawValue();
	}

	@SuppressWarnings({"deprecation"})
	public long getCapacity() {
		return getFluidValueCapacity().getRawValue();
	}
}
