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

package reborncore.api.energy;

import org.jspecify.annotations.Nullable;

final class EnergyMover {
	private EnergyMover() {
	}

	static long move(@Nullable EnergyStorage from, @Nullable EnergyStorage to, long maxAmount) {
		if (from == null || to == null || maxAmount <= 0 || !from.supportsExtraction() || !to.supportsInsertion()) {
			return 0;
		}

		long amount = to.insert(from.extract(maxAmount, true), true);
		// stacks only take what splits evenly
		if (amount <= 0 || from.extract(amount, true) != amount) {
			return 0;
		}

		if (to instanceof ForgeEnergy.HandlerStorage target) {
			return push(from, target, amount);
		}
		if (from instanceof ForgeEnergy.HandlerStorage source) {
			return pull(source, to, amount);
		}
		long extracted = from.extract(amount, false);
		long inserted = to.insert(extracted, false);
		if (inserted < extracted) {
			from.addForgeEnergy(ForgeEnergy.toForgeEnergy(extracted - inserted));
		}
		return inserted;
	}

	private static long push(EnergyStorage from, ForgeEnergy.HandlerStorage target, long amount) {
		if (from instanceof ForgeEnergy.HandlerStorage || !from.canAddForgeEnergy()) {
			return 0;
		}
		long before = from.getAmount();
		from.extract(amount, false);
		long offered = ForgeEnergy.toForgeEnergy(amount);
		long left = offered - target.push(offered);
		if (left > 0) {
			from.addForgeEnergy(left);
			return Math.clamp(before - from.getAmount(), 0, amount);
		}
		return amount;
	}

	private static long pull(ForgeEnergy.HandlerStorage source, EnergyStorage to, long amount) {
		if (!to.canAddForgeEnergy()) {
			return 0;
		}
		long wanted = ForgeEnergy.toForgeEnergy(amount);
		long received = source.pull(wanted);
		if (received == wanted) {
			long missing = amount - to.insert(amount, false);
			if (missing > 0) {
				to.addForgeEnergy(ForgeEnergy.toForgeEnergy(missing));
			}
			return amount;
		}
		if (received > 0) {
			long before = to.getAmount();
			to.addForgeEnergy(received);
			return Math.clamp(to.getAmount() - before, 0, amount);
		}
		return 0;
	}
}
