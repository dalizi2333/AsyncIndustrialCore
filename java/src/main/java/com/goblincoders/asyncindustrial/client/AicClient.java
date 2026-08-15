// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.client;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * AIC 客户端装配入口（框架侧）。
 *
 * <p>具体机器的客户端装配（PartialModel / visualizer）在 testMod，经反射加载；
 * main 不 import 具体机器类。</p>
 */
public final class AicClient {
	private static final String FURNACE_CLIENT = "com.goblincoders.asyncindustrial.test.furnace.client.AicFurnaceClient";

	public static void onClientSetup(FMLClientSetupEvent event) {
		try {
			Class<?> client = Class.forName(FURNACE_CLIENT);
			client.getMethod("onClientSetup", FMLClientSetupEvent.class).invoke(null, event);
		} catch (ClassNotFoundException ignored) {
			AsyncIndustrialCore.LOGGER.info("testMod 示例机器客户端不在 classpath，跳过装配");
		} catch (ReflectiveOperationException | RuntimeException e) {
			AsyncIndustrialCore.LOGGER.error("示例机器（testMod）客户端装配失败", e);
		}
	}

	private AicClient() {
	}
}
