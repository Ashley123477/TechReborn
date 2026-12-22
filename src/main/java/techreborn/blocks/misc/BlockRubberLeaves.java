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

package techreborn.blocks.misc;


import techreborn.init.TRContent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.Direction;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import techreborn.init.TRBlockSettings;

public class BlockRubberLeaves extends LeavesBlock {
	public static final MapCodec<BlockRubberLeaves> CODEC = simpleCodec(BlockRubberLeaves::new);

	public BlockRubberLeaves(String name) {
		this(TRBlockSettings.rubberLeaves(name));
		((FireBlock) Blocks.FIRE).setFlammable(this, 30, 60);
	}

	public BlockRubberLeaves(BlockBehaviour.Properties settings) {
		super(settings);
	}

	@Override
	public MapCodec<BlockRubberLeaves> codec() {
		return CODEC;
	}

	@Override
	public void animateTick(BlockState state, Level world, BlockPos pos, RandomSource random) {
		super.animateTick(state, world, pos, random);

		if (random.nextFloat() >= 0.01F) {
			return;
		}

		BlockPos below = pos.below();
		if (!isFaceFull(world.getBlockState(below).getCollisionShape(world, below), Direction.UP)) {
			ParticleUtils.spawnParticleBelow(world, pos, random, TRContent.RUBBER_LEAVES_PARTICLE);
		}
	}
}
