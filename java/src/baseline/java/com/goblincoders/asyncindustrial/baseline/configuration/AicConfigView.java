// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Optional;
import java.util.Set;

/**
 * 只读配置视图，供 Java API / TS / .NET 读取。
 */
public interface AicConfigView {
	Set<AicIdentifier> ids();

	Optional<AicConfigValue<?>> get(AicIdentifier id);

	AicConfig snapshot();
}
