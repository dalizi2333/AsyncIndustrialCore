// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.render;

/**
 * 机器视觉生命周期契约。
 *
 * <p>对应 Flywheel visual 的 update/beginFrame/updateLight/delete；
 * Baseline 不直接 import Flywheel，具体装配在 Adapter。</p>
 */
public interface AicMachineVisual {
	/** 状态变化时更新。 */
	void update(AicMachineVisualState state, float partialTick);

	/** 每帧开始（动态部件/动画）。 */
	void beginFrame(AicMachineVisualState state, float partialTick);

	/** 光照更新。 */
	void updateLight(AicMachineVisualState state, float partialTick);

	/** 删除实例。 */
	void delete();
}
