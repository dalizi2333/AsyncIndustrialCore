// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

/**
 * 注册结果句柄（供后续引用）。
 *
 * <p>26.1.2 适配层映射到 Registrate 的 {@code RegistryEntry} /
 * {@code ItemEntry} / {@code BlockEntry} 或 NeoForge {@code DeferredHolder}。</p>
 */
public interface AicRegistryEntry<T> {
	AicIdentifier id();

	T get();
}
