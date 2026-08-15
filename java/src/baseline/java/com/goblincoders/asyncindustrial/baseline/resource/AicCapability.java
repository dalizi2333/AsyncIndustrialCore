// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/**
 * 类型化能力访问句柄，本质是 {@link AicResourceHandler} 的视图/键。
 *
 * <p>Adapter 把 NeoForge {@code BlockCapability} / Mekanism
 * {@code MultiTypeCapability} 等翻译为本类型注册。</p>
 *
 * @param <T> 该能力对应的实际接口类型（由 Adapter 约定）
 */
public final class AicCapability<T> {
	private final AicIdentifier id;
	private final AicResourceType resourceType;

	private AicCapability(AicIdentifier id, AicResourceType resourceType) {
		this.id = Objects.requireNonNull(id, "id");
		this.resourceType = Objects.requireNonNull(resourceType, "resourceType");
	}

	public static <T> AicCapability<T> of(AicIdentifier id, AicResourceType resourceType) {
		return new AicCapability<>(id, resourceType);
	}

	public AicIdentifier id() {
		return id;
	}

	public AicResourceType resourceType() {
		return resourceType;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof AicCapability<?> that && id.equals(that.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "AicCapability[" + id + ", " + resourceType + "]";
	}
}
