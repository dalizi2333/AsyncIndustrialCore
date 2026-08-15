// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 配置根：一棵配置树（分类 → 配置项）。
 */
public final class AicConfig {
	private final Map<AicIdentifier, AicConfigCategory> categories;

	private AicConfig(Map<AicIdentifier, AicConfigCategory> categories) {
		this.categories = categories;
	}

	public static AicConfig of(Map<AicIdentifier, AicConfigCategory> categories) {
		Map<AicIdentifier, AicConfigCategory> snapshot = new LinkedHashMap<>();
		for (var entry : Objects.requireNonNull(categories, "categories").entrySet()) {
			snapshot.put(entry.getKey(), entry.getValue());
		}
		return new AicConfig(Map.copyOf(snapshot));
	}

	public Optional<AicConfigCategory> category(AicIdentifier categoryId) {
		return Optional.ofNullable(categories.get(categoryId));
	}

	public Set<AicIdentifier> categoryIds() {
		return categories.keySet();
	}

	public Map<AicIdentifier, AicConfigCategory> categories() {
		return categories;
	}
}
