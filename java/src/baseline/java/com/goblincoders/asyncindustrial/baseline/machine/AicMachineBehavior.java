// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

/**
 * 机器行为：状态机、tick、燃料消耗、速度等执行逻辑的挂载点。
 *
 * <p>{@link AicMachineDefinition} 声明“可以怎么工作”，本接口负责“实际怎么工作”。
 * Java 构造定义时直接提供实现；未来 TS 产出同样的定义时，行为由 TS 执行桥
 * 或 .NET 后端替代。</p>
 */
@FunctionalInterface
public interface AicMachineBehavior {
	void tick(AicMachineTickContext context);
}
