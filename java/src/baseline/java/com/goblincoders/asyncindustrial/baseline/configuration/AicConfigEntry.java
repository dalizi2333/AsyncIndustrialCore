// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

/**
 * 注册后句柄：读值/设值/监听。
 */
public interface AicConfigEntry<T> {
	AicIdentifier id();

	AicConfigValueType type();

	T defaultValue();

	T get();

	void set(T value);

	void addListener(AicConfigChangeListener<T> listener);
}
