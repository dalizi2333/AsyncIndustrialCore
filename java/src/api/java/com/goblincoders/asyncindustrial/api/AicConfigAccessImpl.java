// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import java.lang.reflect.Proxy;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;

/**
 * {@link AicConfigAccess} 的反射实现。
 *
 * <p>通过 {@code AicApiBridge.configManager()}（main 侧显式桥）拿到配置管理器，
 * 再经反射调用 Baseline 的 {@code AicConfigManager / AicConfigValue /
 * AicConfigCategory / AicConfigEntry}。本类不 import 任何内部类型。</p>
 */
final class AicConfigAccessImpl implements AicConfigAccess {
	static final AicConfigAccessImpl INSTANCE = new AicConfigAccessImpl();

	private static final String BRIDGE_CLASS = "com.goblincoders.asyncindustrial.AicApiBridge";
	private static final String IDENTIFIER_CLASS = "com.goblincoders.asyncindustrial.baseline.AicIdentifier";
	private static final String VALUE_TYPE_CLASS = "com.goblincoders.asyncindustrial.baseline.configuration.AicConfigValueType";
	private static final String VALUE_CLASS = "com.goblincoders.asyncindustrial.baseline.configuration.AicConfigValue";
	private static final String CATEGORY_CLASS = "com.goblincoders.asyncindustrial.baseline.configuration.AicConfigCategory";
	private static final String ENTRY_CLASS = "com.goblincoders.asyncindustrial.baseline.configuration.AicConfigEntry";
	private static final String LISTENER_CLASS = "com.goblincoders.asyncindustrial.baseline.configuration.AicConfigChangeListener";

	private AicConfigAccessImpl() {
	}

	@Override
	public boolean isAvailable() {
		return AicApi.instance().isBaselinePresent();
	}

	@Override
	public Set<String> ids() {
		Object manager = manager();
		Object idSet = ApiReflection.invoke(manager, manager.getClass(), "ids", new Class<?>[0]);
		Set<String> result = new LinkedHashSet<>();
		if (idSet instanceof Set<?> set) {
			for (Object id : set) {
				result.add(String.valueOf(id));
			}
		}
		return Set.copyOf(result);
	}

	@Override
	public Optional<AicConfigValueView> get(String id) {
		Object manager = manager();
		Object identifier = parseIdentifier(id);
		Object entryOptional = ApiReflection.invoke(manager, manager.getClass(), "entry",
				new Class<?>[] { identifierClass() }, identifier);
		Object entry = ApiReflection.unwrapOptional(entryOptional);
		return entry == null ? Optional.empty() : Optional.of(new View(entry, entryClass()));
	}

	@Override
	public AicConfigValueView register(String categoryId, String valueId, AicConfigType type, Object defaultValue) {
		Object manager = manager();
		Object identifier = parseIdentifier(valueId);
		Object valueType = valueType(type);
		Object value = ApiReflection.invokeStatic(valueClass(), "of",
				new Class<?>[] { identifierClass(), valueTypeClass(), Object.class }, identifier, valueType, defaultValue);
		Object category = ApiReflection.invokeStatic(categoryClass(), "of",
				new Class<?>[] { identifierClass(), String.class }, parseIdentifier(categoryId), categoryId);
		Object entry = ApiReflection.invoke(manager, manager.getClass(), "register",
				new Class<?>[] { categoryClass(), valueClass() }, category, value);
		return new View(entry, entryClass());
	}

	private Object manager() {
		if (!isAvailable()) {
			throw new AicApiException("Baseline 不可用，无法访问配置管理器");
		}
		Class<?> bridge = ApiReflection.forName(BRIDGE_CLASS);
		return ApiReflection.invokeStatic(bridge, "configManager", new Class<?>[0]);
	}

	private Class<?> identifierClass() {
		return ApiReflection.forName(IDENTIFIER_CLASS);
	}

	private Object parseIdentifier(String id) {
		return ApiReflection.invokeStatic(identifierClass(), "parse", new Class<?>[] { String.class }, id);
	}

	private Class<?> valueTypeClass() {
		return ApiReflection.forName(VALUE_TYPE_CLASS);
	}

	private Object valueType(AicConfigType type) {
		@SuppressWarnings({ "rawtypes", "unchecked" })
		Object enumValue = Enum.valueOf((Class) valueTypeClass(), type.name());
		return enumValue;
	}

	private Class<?> valueClass() {
		return ApiReflection.forName(VALUE_CLASS);
	}

	private Class<?> categoryClass() {
		return ApiReflection.forName(CATEGORY_CLASS);
	}

	private Class<?> entryClass() {
		return ApiReflection.forName(ENTRY_CLASS);
	}

	private static Class<?> listenerClass() {
		return ApiReflection.forName(LISTENER_CLASS);
	}

	/** 已注册配置项的反射式视图。 */
	private static final class View implements AicConfigValueView {
		private final Object entry;
		private final Class<?> entryClass;
		private final String id;
		private final AicConfigType type;
		private final Object defaultValue;
		private final Set<Object> strongListenerRefs = new LinkedHashSet<>();

		private View(Object entry, Class<?> entryClass) {
			this.entry = entry;
			this.entryClass = entryClass;
			this.id = String.valueOf(ApiReflection.invoke(entry, entryClass, "id", new Class<?>[0]));
			Object typeValue = ApiReflection.invoke(entry, entryClass, "type", new Class<?>[0]);
			this.type = AicConfigType.valueOf(String.valueOf(typeValue));
			this.defaultValue = ApiReflection.invoke(entry, entryClass, "defaultValue", new Class<?>[0]);
		}

		@Override
		public String id() {
			return id;
		}

		@Override
		public AicConfigType type() {
			return type;
		}

		@Override
		public Object defaultValue() {
			return defaultValue;
		}

		@Override
		public Object get() {
			return ApiReflection.invoke(entry, entryClass, "get", new Class<?>[0]);
		}

		@Override
		public void set(Object value) {
			ApiReflection.invoke(entry, entryClass, "set", new Class<?>[] { Object.class }, value);
		}

		@Override
		public void listen(Consumer<AicConfigChange> listener) {
			if (listener == null) {
				throw new NullPointerException("listener");
			}
			Class<?> listenerInterface = listenerClass();
			Object proxy = Proxy.newProxyInstance(listenerInterface.getClassLoader(), new Class<?>[] { listenerInterface },
					(proxyInstance, method, arguments) -> {
						return switch (method.getName()) {
							case "onChanged" -> {
								if (arguments != null && arguments.length >= 3) {
									listener.accept(new AicConfigChange(id, arguments[1], arguments[2]));
								}
								yield null;
							}
							case "hashCode" -> System.identityHashCode(proxyInstance);
							case "equals" -> proxyInstance == arguments[0];
							case "toString" -> "AicConfigChangeListenerProxy[" + id + "]";
							default -> null;
						};
					});
			strongListenerRefs.add(proxy);
			ApiReflection.invoke(entry, entryClass, "addListener",
					new Class<?>[] { listenerInterface }, proxy);
		}
	}
}
