// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 机器适配器注册表：{@code AicRegistrar.registerMachine} 按机器 id 分派。
 */
public final class AicMachineAdapterRegistry {
	private static final Map<AicIdentifier, AicMachineAdapter> ADAPTERS = new ConcurrentHashMap<>();

	private AicMachineAdapterRegistry() {
	}

	public static void register(AicIdentifier machineId, AicMachineAdapter adapter) {
		Objects.requireNonNull(machineId, "machineId");
		Objects.requireNonNull(adapter, "adapter");
		if (ADAPTERS.putIfAbsent(machineId, adapter) != null) {
			throw new IllegalStateException("机器适配器重复注册: " + machineId);
		}
	}

	public static Optional<AicMachineAdapter> find(AicIdentifier machineId) {
		return Optional.ofNullable(ADAPTERS.get(machineId));
	}
}
