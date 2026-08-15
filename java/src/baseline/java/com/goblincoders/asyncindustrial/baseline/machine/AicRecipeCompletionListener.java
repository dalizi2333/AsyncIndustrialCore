// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

/**
 * “完成一次加工”回调点。
 *
 * <p>机器核心逻辑只负责推进状态与端口物流；配方使用追踪、成就、统计等
 * 环境侧行为由 Adapter 通过本回调接线（如强化熔炉的 {@code setRecipeUsed}）。</p>
 */
@FunctionalInterface
public interface AicRecipeCompletionListener {
	AicRecipeCompletionListener NOOP = (machine, recipe) -> {
	};

	void onRecipeCompleted(AicMachineState machine, AicRecipe recipe);
}
