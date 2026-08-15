// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.baseline.AicBlockPos;
import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import com.goblincoders.asyncindustrial.baseline.AicFuelProvider;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicServerLevel;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Map;
import java.util.Objects;

/**
 * {@code ServerLevel} → {@link AicServerLevel} 通用适配。
 *
 * <p>配方查找器与方块状态映射由具体机器提供（强化熔炉见 testMod 的
 * {@code AicFurnaceLevelAdapter}）。</p>
 */
public final class ServerLevelAdapter2612 implements AicServerLevel {
	private final ServerLevel level;
	private final AicBlockStateMapper2612 blockStateMapper;
	private final Map<AicIdentifier, AicRecipeLookup> recipeLookups;
	private final AicFuelProvider fuelProvider;

	public ServerLevelAdapter2612(ServerLevel level, AicBlockStateMapper2612 blockStateMapper,
			Map<AicIdentifier, AicRecipeLookup> recipeLookups, AicFuelProvider fuelProvider) {
		this.level = Objects.requireNonNull(level, "level");
		this.blockStateMapper = Objects.requireNonNull(blockStateMapper, "blockStateMapper");
		this.recipeLookups = Map.copyOf(Objects.requireNonNull(recipeLookups, "recipeLookups"));
		this.fuelProvider = Objects.requireNonNull(fuelProvider, "fuelProvider");
	}

	@Override
	public boolean isClientSide() {
		return false;
	}

	@Override
	public AicBlockState getBlockState(AicBlockPos pos) {
		return blockStateMapper.toAic(level.getBlockState(AicIdentifierMappings.toMc(pos)));
	}

	@Override
	public void setBlock(AicBlockPos pos, AicBlockState state) {
		var mcPos = AicIdentifierMappings.toMc(pos);
		level.setBlock(mcPos, blockStateMapper.apply(level.getBlockState(mcPos), state), 3);
	}

	@Override
	public void setBlockAndUpdate(AicBlockPos pos, AicBlockState state) {
		var mcPos = AicIdentifierMappings.toMc(pos);
		level.setBlockAndUpdate(mcPos, blockStateMapper.apply(level.getBlockState(mcPos), state));
	}

	@Override
	public void setChanged(AicBlockPos pos, AicBlockState state) {
		BlockEntity blockEntity = level.getBlockEntity(AicIdentifierMappings.toMc(pos));
		if (blockEntity != null) {
			blockEntity.setChanged();
		}
	}

	@Override
	public AicRecipeLookup recipeLookup(AicIdentifier recipeType) {
		AicRecipeLookup lookup = recipeLookups.get(recipeType);
		return lookup != null ? lookup : input -> null;
	}

	@Override
	public AicFuelProvider fuelValues() {
		return fuelProvider;
	}
}
