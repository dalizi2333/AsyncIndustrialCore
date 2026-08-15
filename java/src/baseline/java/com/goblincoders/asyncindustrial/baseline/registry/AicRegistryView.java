// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Collection;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 对游戏注册表的中立只读视图。
 *
 * <p>Adapter 从 MC/NeoForge 注册表填充；其他 mod 注册的内容同样可见，
 * .NET / TS 通过同一套镜像读取。</p>
 */
public interface AicRegistryView<T> {
	/** 注册表中的一个条目。 */
	record Entry<T>(AicIdentifier id, T value) {
		public Entry {
			java.util.Objects.requireNonNull(id, "id");
			java.util.Objects.requireNonNull(value, "value");
		}
	}

	int size();

	Set<AicIdentifier> ids();

	Optional<T> get(AicIdentifier id);

	boolean contains(AicIdentifier id);

	Collection<Entry<T>> entries();

	static <T> AicRegistryView<T> of(Map<AicIdentifier, T> values) {
		Map<AicIdentifier, T> snapshot = Map.copyOf(values);
		return new AicRegistryView<>() {
			@Override
			public int size() {
				return snapshot.size();
			}

			@Override
			public Set<AicIdentifier> ids() {
				return snapshot.keySet();
			}

			@Override
			public Optional<T> get(AicIdentifier id) {
				return Optional.ofNullable(snapshot.get(id));
			}

			@Override
			public boolean contains(AicIdentifier id) {
				return snapshot.containsKey(id);
			}

			@Override
			public Collection<Entry<T>> entries() {
				return snapshot.entrySet().stream().map(entry -> new Entry<>(entry.getKey(), entry.getValue())).toList();
			}
		};
	}

	static <T> AicRegistryView<T> empty() {
		return of(Map.of());
	}
}
