// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import net.minecraft.world.level.block.state.BlockState;

/**
 * 具体方块状态 ↔ {@link AicBlockState} 的映射器。
 *
 * <p>机器方块属性各不相同（furnace 是 FACING/LIT），由具体机器的 Adapter
 * 提供实现；通用世界适配器只调用本接口。</p>
 */
public interface AicBlockStateMapper2612 {
	AicBlockState toAic(BlockState state);

	BlockState apply(BlockState current, AicBlockState desired);
}
