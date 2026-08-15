// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.function.Supplier;

/**
 * 方块注册执行器：Baseline 只使用 {@link AicIdentifier}，不出现 MC/NeoForge/Registrate 类型。
 */
public interface AicBlockRegistrar {
	AicRegistryEntry<?> register(AicIdentifier id, Supplier<?> factory);
}
