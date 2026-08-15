// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;

import java.util.Objects;

/**
 * 统一资源：资源类型标识 + 具体内容。
 *
 * <p>物品、流体、能量、化学品不是特例，都是“某种资源的存储与转移”。
 * 内容对象的具体形状由 Adapter 约定（如 {@code AicItemStack}），
 * Baseline 核心逻辑只通过 {@link AicResourceType} 分派。</p>
 */
public record AicResource(AicResourceType type, Object content) {
	public AicResource {
		Objects.requireNonNull(type, "type");
	}

	public static AicResource of(AicResourceType type, Object content) {
		return new AicResource(type, content);
	}

	/** 内容为物品栈时的便捷视图。 */
	public static AicResource item(AicItemStack stack) {
		return new AicResource(AicResourceType.ITEM, stack);
	}

	public boolean isEmpty() {
		if (content == null) {
			return true;
		}
		return content instanceof AicItemStack stack && stack.isEmpty();
	}

	/** 按类型转换内容；类型不匹配抛出 {@link ClassCastException}。 */
	@SuppressWarnings("unchecked")
	public <T> T contentAs(Class<T> expectedType) {
		Objects.requireNonNull(expectedType, "expectedType");
		return (T) content;
	}
}
