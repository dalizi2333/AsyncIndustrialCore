// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial;

import com.goblincoders.asyncindustrial.baseline.configuration.AicConfigManager;
import com.goblincoders.asyncindustrial.config.AicConfigAdapter2612;

/**
 * API 反射访问的显式桥（main 侧）。
 *
 * <p>api source set 不 import 本类，通过类名反射调用；本类把 Adapter 初始化和
 * Baseline 配置管理器打包成稳定入口，避免 API 直接依赖具体 Adapter 类名。
 * 正式 mod jar 内含本桥，API 单独打包时缺桥即视为 Baseline 不可用。</p>
 */
public final class AicApiBridge {
	private AicApiBridge() {
	}

	/** 返回全局配置管理器（会触发 Adapter 的 Configuration 持久化桥初始化）。 */
	public static AicConfigManager configManager() {
		AicConfigAdapter2612.initialize();
		return AicConfigAdapter2612.manager();
	}
}
