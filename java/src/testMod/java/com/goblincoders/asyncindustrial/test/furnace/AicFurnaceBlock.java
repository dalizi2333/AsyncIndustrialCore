// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * 强化熔炉方块（testMod 示例机器，26.1.2 Adapter 类）。
 *
 * <p>调试阶段完全套用原版熔炉方块行为（朝向、点燃态、粒子、GUI），
 * tick 委托给 Baseline 的 {@link AicFurnaceLogic}。</p>
 */
public class AicFurnaceBlock extends AbstractFurnaceBlock {
	public static final MapCodec<AicFurnaceBlock> CODEC = simpleCodec(AicFurnaceBlock::new);

	public AicFurnaceBlock(Properties properties) {
		super(properties);
	}

	@Override
	public MapCodec<AicFurnaceBlock> codec() {
		return CODEC;
	}

	@Override
	public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
		return new AicFurnaceBlockEntity(AicFurnaceMachineAdapter.furnaceEntityType(), pos, state);
	}

	@Override
	public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
		// 不用 createFurnaceTicker：强化熔炉走 Baseline 的多配方兼容 tick
		if (!(level instanceof ServerLevel serverLevel)) {
			return null;
		}
		return createTickerHelper(type, AicFurnaceMachineAdapter.furnaceEntityType(),
				(innerLevel, pos, st, entity) -> AicFurnaceBlockEntity.aicServerTick(serverLevel, pos, st, entity));
	}

	@Override
	protected void openContainer(Level level, BlockPos pos, Player player) {
		BlockEntity blockEntity = level.getBlockEntity(pos);
		if (blockEntity instanceof MenuProvider provider) {
			player.openMenu(provider);
			player.awardStat(Stats.INTERACT_WITH_FURNACE);
		}
	}

	@Override
	public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
		if (!state.getValue(LIT)) {
			return;
		}

		double x = pos.getX() + 0.5;
		double y = pos.getY();
		double z = pos.getZ() + 0.5;
		if (random.nextDouble() < 0.1) {
			level.playLocalSound(x, y, z, SoundEvents.FURNACE_FIRE_CRACKLE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
		}

		Direction direction = state.getValue(FACING);
		Direction.Axis axis = direction.getAxis();
		double s = random.nextDouble() * 0.6 - 0.3;
		double dx = axis == Direction.Axis.X ? direction.getStepX() * 0.52 : s;
		double dy = random.nextDouble() * 6.0 / 16.0;
		double dz = axis == Direction.Axis.Z ? direction.getStepZ() * 0.52 : s;
		level.addParticle(ParticleTypes.SMOKE, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
		level.addParticle(ParticleTypes.FLAME, x + dx, y + dy, z + dz, 0.0, 0.0, 0.0);
	}
}
