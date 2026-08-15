// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 配置分类。
 */
public final class AicConfigCategory {
	private final AicIdentifier id;
	private final String displayName;
	private final Map<AicIdentifier, AicConfigValue<?>> values = new LinkedHashMap<>();

	public AicConfigCategory(AicIdentifier id, String displayName) {
		this.id = Objects.requireNonNull(id, "id");
		this.displayName = Objects.requireNonNull(displayName, "displayName");
	}

	public static AicConfigCategory of(AicIdentifier id, String displayName) {
		return new AicConfigCategory(id, displayName);
	}

	public AicIdentifier id() {
		return id;
	}

	public String displayName() {
		return displayName;
	}

	public AicConfigCategory add(AicConfigValue<?> value) {
		Objects.requireNonNull(value, "value");
		AicConfigValue<?> previous = values.putIfAbsent(value.id(), value);
		if (previous != null && previous != value) {
			throw new IllegalStateException("配置项重复注册: " + value.id());
		}
		return this;
	}

	public Optional<AicConfigValue<?>> get(AicIdentifier valueId) {
		return Optional.ofNullable(values.get(valueId));
	}

	public Set<AicIdentifier> ids() {
		return Set.copyOf(values.keySet());
	}

	public Collection<AicConfigValue<?>> values() {
		return values.values().stream().toList();
	}

	Map<AicIdentifier, AicConfigValue<?>> mutableValues() {
		return values;
	}
}
