// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * 配置管理器：统一管理默认值、当前值、校验与持久化桥接。
 *
 * <p>读取方拿到的总是“有默认值的有效值”；变更可观察，不靠轮询。
 * 持久化/UI 由 Adapter（26.1.2 用 Configuration 库）落地。</p>
 */
public final class AicConfigManager implements AicConfigRegistrar, AicConfigView {
	private final Map<AicIdentifier, AicConfigCategory> categories = new LinkedHashMap<>();
	private final Map<AicIdentifier, ConfigEntryImpl<?>> entries = new LinkedHashMap<>();

	@Override
	public synchronized <T> AicConfigEntry<T> register(AicConfigCategory category, AicConfigValue<T> value) {
		Objects.requireNonNull(category, "category");
		Objects.requireNonNull(value, "value");
		if (entries.containsKey(value.id())) {
			throw new IllegalStateException("配置项重复注册: " + value.id());
		}
		AicConfigCategory target = categories.computeIfAbsent(category.id(), ignored -> category);
		target.add(value);
		ConfigEntryImpl<T> entry = new ConfigEntryImpl<>(value);
		entries.put(value.id(), entry);
		return entry;
	}

	/** 注册到 AIC 默认分类。 */
	public <T> AicConfigEntry<T> register(AicConfigValue<T> value) {
		return register(AicConfigCategory.of(AicIdentifier.of("general"), "General"), value);
	}

	public synchronized Optional<AicConfigEntry<?>> entry(AicIdentifier id) {
		return Optional.ofNullable(entries.get(id));
	}

	@Override
	public synchronized Set<AicIdentifier> ids() {
		return Set.copyOf(entries.keySet());
	}

	@Override
	public synchronized Optional<AicConfigValue<?>> get(AicIdentifier id) {
		return Optional.ofNullable(entries.get(id)).map(entry -> entry.value);
	}

	@Override
	public synchronized AicConfig snapshot() {
		Map<AicIdentifier, AicConfigCategory> snapshot = new LinkedHashMap<>();
		for (var entry : categories.entrySet()) {
			AicConfigCategory source = entry.getValue();
			AicConfigCategory copy = new AicConfigCategory(source.id(), source.displayName());
			for (var value : source.mutableValues().values()) {
				copy.add(copyOf(value));
			}
			snapshot.put(entry.getKey(), copy);
		}
		return AicConfig.of(snapshot);
	}

	private static <T> AicConfigValue<?> copyOf(AicConfigValue<T> value) {
		AicConfigValue<T> copied = AicConfigValue.of(value.id(), value.type(), value.defaultValue())
				.withAllowedValues(value.allowedValues());
		copied.set(value.get());
		return copied;
	}

	/** 全部恢复默认值。 */
	public synchronized void resetAll() {
		for (ConfigEntryImpl<?> entry : entries.values()) {
			entry.resetToDefault();
		}
	}

	/**
	 * 应用外部快照（如 Adapter 从 Configuration 库读入的磁盘值）。
	 * 两阶段提交：先全量校验，全部通过后才逐条写入；
	 * 任一条校验失败即抛出异常，不产生部分变更。
	 */
	public synchronized void apply(AicConfigView view) {
		Objects.requireNonNull(view, "view");
		Map<AicIdentifier, Object> staged = new LinkedHashMap<>();
		for (AicIdentifier id : view.ids()) {
			AicConfigValue<?> external = view.get(id).orElse(null);
			if (external != null) {
				staged.put(id, external.get());
			}
		}
		// 阶段一：全量校验
		for (var stage : staged.entrySet()) {
			ConfigEntryImpl<?> entry = entries.get(stage.getKey());
			if (entry != null) {
				entry.validateExternal(stage.getValue());
			}
		}
		// 阶段二：逐条写入（此时不会校验失败）
		for (var stage : staged.entrySet()) {
			ConfigEntryImpl<?> entry = entries.get(stage.getKey());
			if (entry != null) {
				entry.applyExternal(stage.getValue());
			}
		}
	}

	private final class ConfigEntryImpl<T> implements AicConfigEntry<T> {
		private final AicConfigValue<T> value;
		private final List<AicConfigChangeListener<T>> listeners = new ArrayList<>();

		private ConfigEntryImpl(AicConfigValue<T> value) {
			this.value = value;
		}

		@Override
		public AicIdentifier id() {
			return value.id();
		}

		@Override
		public AicConfigValueType type() {
			return value.type();
		}

		@Override
		public T defaultValue() {
			return value.defaultValue();
		}

		@Override
		public synchronized T get() {
			return value.get();
		}

		@Override
		public synchronized void set(T newValue) {
			T oldValue = value.get();
			if (Objects.equals(oldValue, newValue)) {
				return;
			}
			if (value.set(newValue)) {
				notifyChanged(oldValue, newValue);
			}
		}

		@Override
		public void addListener(AicConfigChangeListener<T> listener) {
			Objects.requireNonNull(listener, "listener");
			listeners.add(listener);
		}

		synchronized void resetToDefault() {
			T oldValue = value.get();
			if (value.set(value.defaultValue())) {
				notifyChanged(oldValue, value.defaultValue());
			}
		}

		@SuppressWarnings("unchecked")
		synchronized void validateExternal(Object externalValue) {
			value.validateValue((T) externalValue);
		}

		@SuppressWarnings("unchecked")
		synchronized void applyExternal(Object externalValue) {
			set((T) externalValue);
		}

		private void notifyChanged(T oldValue, T newValue) {
			for (AicConfigChangeListener<T> listener : List.copyOf(listeners)) {
				listener.onChanged(this, oldValue, newValue);
			}
		}
	}
}
