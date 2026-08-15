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
	private static final String FURNACE_CLIENT = "com.goblincoders.asyncindustrial.test.furnace.client.AicFurnaceClient";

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

	/**
	 * 客户端构造期尽早触发示例机器客户端类静态初始化。
	 *
	 * <p>PartialModel 静态字段必须在 {@code ModelEvent.RegisterStandalone} 前创建
	 * （Flywheel 会把已创建的 PartialModel 纳入独立烘焙）；在 mod 构造期做
	 * {@code Class.forName} 触发 {@code AicFurnaceClient} 静态初始化即可恢复
	 * 旧实现的加载时序保证。仅客户端调用。</p>
	 */
	public static void registerClientModelsEarly() {
		try {
			Class.forName(FURNACE_CLIENT);
		} catch (ClassNotFoundException ignored) {
			AsyncIndustrialCore.LOGGER.info("testMod 示例机器客户端不在 classpath，跳过模型预加载");
		} catch (LinkageError | RuntimeException e) {
			AsyncIndustrialCore.LOGGER.error("示例机器客户端模型预加载失败", e);
		}
	}
}
