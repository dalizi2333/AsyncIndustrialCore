// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;

/**
 * 无头冒烟模块加载入口。
 *
 * <p>smoke 类在开发期 mod 的 classloader 可见范围内（mod source sets 包含
 * smoke），但只有 {@code runServerSmoke} 设置系统属性
 * {@code aic.smoke.enabled=true} 时才安装监听；普通 runClient/runServer
 * 与正式 jar 均不触发，行为不变。</p>
 */
public final class AicSmokeBootstrap {
	/** runServerSmoke 注入的开关属性。 */
	public static final String SMOKE_ENABLED_PROPERTY = "aic.smoke.enabled";
	private static final String SMOKE_CLASS = "com.goblincoders.asyncindustrial.smoke.AicSmoke";

	private AicSmokeBootstrap() {
	}

	public static void installIfEnabled() {
		if (!Boolean.getBoolean(SMOKE_ENABLED_PROPERTY)) {
			return;
		}
		try {
			Class<?> smoke = Class.forName(SMOKE_CLASS);
			smoke.getMethod("install").invoke(null);
		} catch (ClassNotFoundException ignored) {
			AsyncIndustrialCore.LOGGER.warn("无头冒烟已启用但 smoke 类不在 classpath");
		} catch (ReflectiveOperationException | RuntimeException e) {
			AsyncIndustrialCore.LOGGER.error("无头冒烟模块加载失败", e);
		}
	}
}
