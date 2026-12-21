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

import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import org.jspecify.annotations.Nullable;

public abstract class SimpleSidedEnergyContainer extends SnapshotJournal<Long> {
	public long amount = 0;
	private final SideStorage[] sides = new SideStorage[7];

	protected SimpleSidedEnergyContainer() {
		for (Direction direction : Direction.values()) {
			sides[direction.get3DDataValue()] = new SideStorage(direction);
		}
		sides[6] = new SideStorage(null);
	}

	public abstract long getCapacity();

	public abstract long getMaxInsert(@Nullable Direction side);

	public abstract long getMaxExtract(@Nullable Direction side);

	public EnergyStorage getSideStorage(@Nullable Direction side) {
		return sides[side == null ? 6 : side.get3DDataValue()];
	}

	@Override
	protected Long createSnapshot() {
		return amount;
	}

	@Override
	protected void revertToSnapshot(Long snapshot) {
		amount = snapshot;
	}

	@Override
	protected final void onRootCommit(Long originalAmount) {
		onFinalCommit();
	}

	protected void onFinalCommit() {
	}

	private class SideStorage implements EnergyStorage {
		private final @Nullable Direction side;

		private SideStorage(@Nullable Direction side) {
			this.side = side;
		}

		@Override
		public boolean supportsInsertion() {
			return getMaxInsert(side) > 0;
		}

		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			long inserted = Math.min(getMaxInsert(side), Math.min(maxAmount, SimpleSidedEnergyContainer.this.getCapacity() - amount));
			if (inserted <= 0) {
				return 0;
			}
			updateSnapshots(transaction);
			amount += inserted;
			return inserted;
		}

		@Override
		public boolean supportsExtraction() {
			return getMaxExtract(side) > 0;
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			long extracted = Math.min(getMaxExtract(side), Math.min(maxAmount, amount));
			if (extracted <= 0) {
				return 0;
			}
			updateSnapshots(transaction);
			amount -= extracted;
			return extracted;
		}

		@Override
		public long getAmount() {
			return amount;
		}

		@Override
		public long getCapacity() {
			return SimpleSidedEnergyContainer.this.getCapacity();
		}
	}
}
