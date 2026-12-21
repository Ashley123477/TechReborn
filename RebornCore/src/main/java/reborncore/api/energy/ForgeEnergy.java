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

import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;
import reborncore.common.RebornCoreConfig;

// E <-> FE, whole units only
public final class ForgeEnergy {
	private static final int MAX_ATTEMPTS = 8;

	private ForgeEnergy() {
	}

	public static int rate() {
		return Math.max(1, RebornCoreConfig.forgeEnergyRate);
	}

	public static EnergyHandler toHandler(EnergyStorage storage) {
		return new StorageHandler(storage);
	}

	public static EnergyStorage fromHandler(EnergyHandler handler) {
		return handler instanceof StorageHandler(EnergyStorage storage) ? storage : new HandlerStorage(handler);
	}

	private static long toForgeEnergy(long amount) {
		int rate = rate();
		return amount > Long.MAX_VALUE / rate ? Long.MAX_VALUE : amount * rate;
	}

	private record StorageHandler(EnergyStorage storage) implements EnergyHandler {
		@Override
		public long getAmountAsLong() {
			return toForgeEnergy(storage.getAmount());
		}

		@Override
		public long getCapacityAsLong() {
			return toForgeEnergy(storage.getCapacity());
		}

		@Override
		public int insert(int amount, TransactionContext transaction) {
			checkNotNegative(amount);
			int rate = rate();
			int offered = amount / rate;
			return offered == 0 ? 0 : Math.toIntExact(storage.insert(offered, transaction) * rate);
		}

		@Override
		public int extract(int amount, TransactionContext transaction) {
			checkNotNegative(amount);
			int rate = rate();
			int wanted = amount / rate;
			return wanted == 0 ? 0 : Math.toIntExact(storage.extract(wanted, transaction) * rate);
		}

		private static void checkNotNegative(int amount) {
			if (amount < 0) {
				throw new IllegalArgumentException("Amount can not be negative: " + amount);
			}
		}
	}

	private record HandlerStorage(EnergyHandler handler) implements EnergyStorage {
		@Override
		public long insert(long maxAmount, TransactionContext transaction) {
			return transfer(handler::insert, maxAmount, transaction);
		}

		@Override
		public long extract(long maxAmount, TransactionContext transaction) {
			return transfer(handler::extract, maxAmount, transaction);
		}

		@Override
		public long getAmount() {
			return handler.getAmountAsLong() / rate();
		}

		@Override
		public long getCapacity() {
			return handler.getCapacityAsLong() / rate();
		}

		// can stop partway through a unit, so ask again
		private static long transfer(Operation operation, long maxAmount, TransactionContext transaction) {
			int rate = rate();
			int amount = (int) Math.min(maxAmount, Integer.MAX_VALUE / rate) * rate;

			for (int attempt = 0; attempt < MAX_ATTEMPTS && amount > 0; attempt++) {
				int moved;
				try (Transaction nested = Transaction.open(transaction)) {
					moved = operation.apply(amount, nested);
					if (moved == amount) {
						nested.commit();
						return moved / rate;
					}
				}
				if (moved > amount) {
					return 0;
				}
				amount = moved - moved % rate;
			}
			return 0;
		}

		private interface Operation {
			int apply(int amount, TransactionContext transaction);
		}
	}
}
