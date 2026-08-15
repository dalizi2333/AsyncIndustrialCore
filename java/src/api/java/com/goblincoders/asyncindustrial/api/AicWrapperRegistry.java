// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 附属 mod 向 TS wrapper 注册新能力的扩展点（未来）。
 *
 * <p>当前为 API 侧本地注册表占位：TS Bridge 落地前先把“注册/查询能力
 * 实现”的稳定表面定下来；实现对象由调用方约定。</p>
 */
public final class AicWrapperRegistry {
	private static final class Holder {
		private static final AicWrapperRegistry INSTANCE = new AicWrapperRegistry();
	}

	private final Map<String, Object> wrappers = new ConcurrentHashMap<>();

	private AicWrapperRegistry() {
	}

	public static AicWrapperRegistry instance() {
		return Holder.INSTANCE;
	}

	/** 注册一个能力实现（重复 id 抛出异常）。 */
	public void register(String capabilityId, Object wrapper) {
		if (capabilityId == null || capabilityId.isBlank()) {
			throw new IllegalArgumentException("capabilityId 不能为空");
		}
		if (wrapper == null) {
			throw new NullPointerException("wrapper");
		}
		if (wrappers.putIfAbsent(capabilityId, wrapper) != null) {
			throw new IllegalStateException("wrapper 重复注册: " + capabilityId);
		}
	}

	public Optional<Object> get(String capabilityId) {
		return Optional.ofNullable(wrappers.get(capabilityId));
	}

	public Set<String> ids() {
		return Set.copyOf(wrappers.keySet());
	}
}
