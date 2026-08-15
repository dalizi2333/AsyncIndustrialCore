// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistryEntry;

/**
 * 具体机器的 26.1.2 适配器：把 {@link AicMachineDefinition} 落到 MC/NeoForge。
 *
 * <p>具体机器（如强化熔炉）在 testMod 中实现本接口；Adapters 主框架
 * （main）不 import 具体机器类，保持依赖方向 testMod → main → baseline。</p>
 */
public interface AicMachineAdapter {
	AicIdentifier machineId();

	AicRegistryEntry<?> register(AicRegistrar registrar, AicMachineDefinition definition);
}
