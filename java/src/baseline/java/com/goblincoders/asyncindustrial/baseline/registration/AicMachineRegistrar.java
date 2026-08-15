// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;

/**
 * 机器注册入口：消费 {@link AicMachineDefinition}，不依赖 MC/NeoForge/Registrate。
 *
 * <p>机器定义声明需要哪些方块/物品/创造物品栏/配方类型/配方，
 * 实现方（如 26.1.2 Adapter 的 Registrate 落地）负责执行。</p>
 */
public interface AicMachineRegistrar {
	AicRegistryEntry<?> registerMachine(AicMachineDefinition definition);
}
