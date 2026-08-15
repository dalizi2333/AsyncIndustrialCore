// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import java.util.Objects;
import java.util.regex.Pattern;

/**
 * 跨版本资源标识符抽象。
 *
 * <p>26.1.2 适配层翻译为 {@code net.minecraft.resources.Identifier}，
 * 26.3 同样使用 {@code Identifier}，旧版本适配层可翻译为 {@code ResourceLocation}。</p>
 *
 * <p>命名空间与路径使用小写字母、数字与 {@code _ . - /}，与 Minecraft
 * 资源位置规则对齐；Baseline 不依赖 MC 类型，因此自行校验。</p>
 */
public final class AicIdentifier {
	/** 默认命名空间（AIC 自身）。 */
	public static final String DEFAULT_NAMESPACE = "asyncindustrial";

	private static final Pattern NAMESPACE_PATTERN = Pattern.compile("[a-z0-9_.-]+");
	private static final Pattern PATH_PATTERN = Pattern.compile("[a-z0-9/._-]+");

	private final String namespace;
	private final String path;

	private AicIdentifier(String namespace, String path) {
		this.namespace = Objects.requireNonNull(namespace, "namespace");
		this.path = Objects.requireNonNull(path, "path");
	}

	/** 使用 AIC 默认命名空间创建标识符。 */
	public static AicIdentifier of(String path) {
		return of(DEFAULT_NAMESPACE, path);
	}

	/** 使用显式命名空间创建标识符，例如 {@code of("minecraft", "iron_ingot")}。 */
	public static AicIdentifier of(String namespace, String path) {
		Objects.requireNonNull(namespace, "namespace");
		Objects.requireNonNull(path, "path");
		if (!NAMESPACE_PATTERN.matcher(namespace).matches()) {
			throw new IllegalArgumentException("非法命名空间: " + namespace);
		}
		if (!PATH_PATTERN.matcher(path).matches()) {
			throw new IllegalArgumentException("非法路径: " + path);
		}
		return new AicIdentifier(namespace, path);
	}

	/** 解析 {@code namespace:path}；无冒号时视为 AIC 默认命名空间路径。 */
	public static AicIdentifier parse(String text) {
		Objects.requireNonNull(text, "text");
		int separator = text.indexOf(':');
		if (separator < 0) {
			return of(text);
		}
		return of(text.substring(0, separator), text.substring(separator + 1));
	}

	public String namespace() {
		return namespace;
	}

	public String path() {
		return path;
	}

	@Override
	public String toString() {
		return namespace + ":" + path;
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AicIdentifier that)) {
			return false;
		}
		return namespace.equals(that.namespace) && path.equals(that.path);
	}

	@Override
	public int hashCode() {
		return Objects.hash(namespace, path);
	}
}
