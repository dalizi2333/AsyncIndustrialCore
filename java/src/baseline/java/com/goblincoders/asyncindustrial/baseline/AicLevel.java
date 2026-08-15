// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

/**
 * 客户端/服务端通用世界操作抽象。
 *
 * <p>只包含机器逻辑需要的最小操作面；适配层翻译为 Minecraft {@code Level}。</p>
 */
public interface AicLevel {
	/** 当前世界是否在客户端。 */
	boolean isClientSide();

	/** 读取某处方块状态。 */
	AicBlockState getBlockState(AicBlockPos pos);

	/** 设置方块状态（不触发通知）。 */
	void setBlock(AicBlockPos pos, AicBlockState state);

	/** 设置方块状态并通知客户端更新。 */
	default void setBlockAndUpdate(AicBlockPos pos, AicBlockState state) {
		setBlock(pos, state);
	}

	/** 标记方块实体变更（写存档/同步）。 */
	void setChanged(AicBlockPos pos, AicBlockState state);
}
