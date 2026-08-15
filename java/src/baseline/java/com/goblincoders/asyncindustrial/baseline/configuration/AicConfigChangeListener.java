// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

/**
 * 配置变更监听。
 */
@FunctionalInterface
public interface AicConfigChangeListener<T> {
	void onChanged(AicConfigEntry<T> entry, T oldValue, T newValue);
}
