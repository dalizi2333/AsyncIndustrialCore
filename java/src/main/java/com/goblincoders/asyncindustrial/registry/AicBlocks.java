// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.registry;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import com.goblincoders.asyncindustrial.block.AicFurnaceBlock;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * AIC 方块注册表。
 *
 * <p>强化熔炉的方块属性完全对齐原版熔炉（见基线 Blocks.java 的 FURNACE 定义），
 * 点燃态发光 13。</p>
 */
public final class AicBlocks {
	public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(AsyncIndustrialCore.MOD_ID);

	public static final DeferredBlock<AicFurnaceBlock> FURNACE = BLOCKS.registerBlock("furnace", AicFurnaceBlock::new,
			AicBlocks::furnaceProperties);

	/** 对齐基线 Blocks.java 的原版熔炉属性，点燃态发光升到海晶灯级 15（强化版）。 */
	private static BlockBehaviour.Properties furnaceProperties() {
		return BlockBehaviour.Properties.of()
				.mapColor(MapColor.STONE)
				.sound(SoundType.STONE)
				.requiresCorrectToolForDrops()
				.strength(3.5F)
				.lightLevel(AicBlocks::furnaceLight);
	}

	private static int furnaceLight(BlockState state) {
		return state.getValue(AbstractFurnaceBlock.LIT) ? 15 : 0;
	}

	private AicBlocks() {
	}
}
