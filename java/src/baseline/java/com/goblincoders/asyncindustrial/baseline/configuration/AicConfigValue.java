// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * 配置项：id、类型、默认值、当前值、校验、允许值。
 *
 * <p>值变更由 {@link AicConfigManager} 统一管理并通知监听器；
 * 本类的 {@link #set(Object)} 只做本地校验与替换。</p>
 */
public final class AicConfigValue<T> {
	private final AicIdentifier id;
	private final AicConfigValueType type;
	private final T defaultValue;
	private final Set<T> allowedValues;
	private final Predicate<T> validator;
	private T currentValue;

	private AicConfigValue(AicIdentifier id, AicConfigValueType type, T defaultValue, Set<T> allowedValues, Predicate<T> validator) {
		this.id = Objects.requireNonNull(id, "id");
		this.type = Objects.requireNonNull(type, "type");
		this.defaultValue = Objects.requireNonNull(defaultValue, "defaultValue");
		this.allowedValues = Set.copyOf(allowedValues);
		this.validator = validator != null ? validator : value -> true;
		validate(defaultValue);
		this.currentValue = defaultValue;
	}

	public static <T> AicConfigValue<T> of(AicIdentifier id, AicConfigValueType type, T defaultValue) {
		return new AicConfigValue<>(id, type, defaultValue, Set.of(), null);
	}

	/** 限定允许值集合（空集表示不限制）。 */
	public AicConfigValue<T> withAllowedValues(Set<T> newAllowedValues) {
		return new AicConfigValue<>(id, type, defaultValue, newAllowedValues, validator);
	}

	/** 附加校验器。 */
	public AicConfigValue<T> withValidator(Predicate<T> newValidator) {
		Objects.requireNonNull(newValidator, "newValidator");
		validateAgainst(newValidator, defaultValue);
		return new AicConfigValue<>(id, type, defaultValue, allowedValues, newValidator);
	}

	public AicIdentifier id() {
		return id;
	}

	public AicConfigValueType type() {
		return type;
	}

	public T defaultValue() {
		return defaultValue;
	}

	public synchronized T get() {
		return currentValue;
	}

	/** 校验通过则替换当前值并返回 {@code true}。 */
	public synchronized boolean set(T newValue) {
		validate(newValue);
		this.currentValue = newValue;
		return true;
	}

	public Set<T> allowedValues() {
		return allowedValues;
	}

	/** 只校验不写入（供两阶段提交使用）。 */
	public void validateValue(T value) {
		validate(value);
	}

	private void validate(T value) {
		Objects.requireNonNull(value, "value");
		validateAgainst(validator, value);
		if (!allowedValues.isEmpty() && !allowedValues.contains(value)) {
			throw new IllegalArgumentException("配置 " + id + " 的值不在允许集合中: " + value);
		}
	}

	private static <T> void validateAgainst(Predicate<T> predicate, T value) {
		if (!predicate.test(value)) {
			throw new IllegalArgumentException("配置值校验失败: " + value);
		}
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof AicConfigValue<?> that && id.equals(that.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "AicConfigValue[" + id + "=" + currentValue + ", default=" + defaultValue + "]";
	}
}
