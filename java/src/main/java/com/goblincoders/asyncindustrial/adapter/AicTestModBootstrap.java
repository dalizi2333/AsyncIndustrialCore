// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import net.neoforged.bus.api.IEventBus;

/**
 * 反射式加载示例/测试机器（强化熔炉）。
 *
 * <p>main（框架 Adapter）不 import testMod 具体机器类；正式 jar 不含
 * testMod 时 {@code ClassNotFoundException} 静默跳过，mod 仍是纯框架库。</p>
 */
public final class AicTestModBootstrap {
	private static final String FURNACE_BOOTSTRAP = "com.goblincoders.asyncindustrial.test.furnace.AicFurnaceBootstrap";

	private AicTestModBootstrap() {
	}

	public static void registerIfPresent(IEventBus modEventBus) {
		try {
			Class<?> bootstrap = Class.forName(FURNACE_BOOTSTRAP);
			bootstrap.getMethod("register", IEventBus.class).invoke(null, modEventBus);
		} catch (ClassNotFoundException ignored) {
			AsyncIndustrialCore.LOGGER.info("testMod 示例机器不在 classpath，跳过注册（正式框架库模式）");
		} catch (ReflectiveOperationException | RuntimeException e) {
			AsyncIndustrialCore.LOGGER.error("示例机器（testMod）注册失败", e);
		}
	}
}
