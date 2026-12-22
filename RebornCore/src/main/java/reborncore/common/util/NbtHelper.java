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

package reborncore.common.util;

import com.mojang.serialization.Codec;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import reborncore.RebornCore;

import java.util.Optional;

public final class NbtHelper {
	private NbtHelper() {
	}

	public static CompoundTag createChild(CompoundTag tag, String key) {
		CompoundTag child = new CompoundTag();
		tag.put(key, child);
		return child;
	}

	public static Optional<CompoundTag> getChild(CompoundTag tag, String key) {
		return tag.contains(key, Tag.TAG_COMPOUND) ? Optional.of(tag.getCompound(key)) : Optional.empty();
	}

	public static <T> void store(CompoundTag tag, String key, Codec<T> codec, T value, HolderLookup.Provider registries) {
		codec.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), value)
			.resultOrPartial(error -> RebornCore.LOGGER.error("Failed to save {}: {}", key, error))
			.ifPresent(encoded -> tag.put(key, encoded));
	}

	public static <T> Optional<T> read(CompoundTag tag, String key, Codec<T> codec, HolderLookup.Provider registries) {
		Tag encoded = tag.get(key);
		if (encoded == null) {
			return Optional.empty();
		}
		return codec.parse(registries.createSerializationContext(NbtOps.INSTANCE), encoded)
			.resultOrPartial(error -> RebornCore.LOGGER.error("Failed to load {}: {}", key, error));
	}
}
