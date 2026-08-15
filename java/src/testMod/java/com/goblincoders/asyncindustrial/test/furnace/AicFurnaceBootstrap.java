// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.adapter.AicMachineAdapterRegistry;
import com.goblincoders.asyncindustrial.registry.AicRegistrate2612;
import net.neoforged.bus.api.IEventBus;

/**
 * 强化熔炉（testMod 示例机器）mod 总线注册入口。
 *
 * <p>由 main 的 {@code AicTestModBootstrap} 反射调用；正式 jar 不含本类时
 * 自动跳过。</p>
 */
public final class AicFurnaceBootstrap {
	private static AicRegistrate2612 registrate;

	private AicFurnaceBootstrap() {
	}

	public static void register(IEventBus modEventBus) {
		registrate = AicRegistrate2612.create();
		registrate.registerEventListeners(modEventBus);

		AicMachineAdapterRegistry.register(AicFurnaceDefinition.ID, AicFurnaceMachineAdapter.INSTANCE);
		registrate.registerMachine(AicFurnaceDefinition.machine());
	}
}
