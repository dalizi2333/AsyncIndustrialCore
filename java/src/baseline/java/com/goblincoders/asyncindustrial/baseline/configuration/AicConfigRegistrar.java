// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

/**
 * 配置注册入口（Java/TS/.NET 都能调用）。
 *
 * <p>{@link AicMachineDefinition} 不注册配置项，只能引用已注册的配置项；
 * 配置项注册必须通过本接口。</p>
 */
public interface AicConfigRegistrar {
	<T> AicConfigEntry<T> register(AicConfigCategory category, AicConfigValue<T> value);
}
