// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.config;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigCategory;
import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigEntry;
import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigManager;
import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigRegistrar;
import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigValue;
import dev.toma.configuration.Configuration;

/**
 * 26.1.2 配置落地：用 Configuration 库做持久化/配置界面，
 * Baseline 只绑定 {@link AicConfigRegistrar} 契约。
 *
 * <p>注册与读取由 Baseline {@link AicConfigManager} 统一管理（默认值/校验/
 * 监听）；持久化桥接为调试阶段实现（见 {@link AicConfigSpec2612}）。</p>
 */
public final class AicConfigAdapter2612 implements AicConfigRegistrar {
	private static final AicConfigManager MANAGER = new AicConfigManager();
	private static volatile boolean initialized;

	public static AicConfigManager manager() {
		initialize();
		return MANAGER;
	}

	/** 在 mod 构造期调用；重复调用安全。 */
	public static synchronized void initialize() {
		if (initialized) {
			return;
		}
		try {
			// Configuration 库注册持久化 spec（调试阶段：仅快照字段）
			Configuration.registerSimpleJsonConfig(AicConfigSpec2612.class);
		} catch (RuntimeException e) {
			AsyncIndustrialCore.LOGGER.error("Configuration 持久化桥接初始化失败", e);
		}
		initialized = true;
	}

	@Override
	public <T> AicConfigEntry<T> register(AicConfigCategory category, AicConfigValue<T> value) {
		initialize();
		return MANAGER.register(category, value);
	}
}
