// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.config;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import dev.toma.configuration.config.Config;

/**
 * Configuration 库持久化桥接 spec。
 *
 * <p>调试阶段只持久化 Baseline 配置树的 JSON 快照；字段级映射（把
 * {@code AicConfigValue} 一一对应到本类字段）在配置项真正落地时展开。</p>
 *
 * <p>TODO（后续任务）：接通读写——Adapter 把 {@code AicConfigManager.snapshot()}
 * 序列化进 {@link #baselineSnapshot} 并从磁盘回读 {@code apply()}；当前字段仅
 * 让 Configuration 库完成文件注册/自动同步链路。</p>
 */
@Config(id = AsyncIndustrialCore.MOD_ID, filename = AsyncIndustrialCore.MOD_ID)
public class AicConfigSpec2612 {
	/** Baseline 配置树快照（JSON，调试阶段；读写桥接见类注释 TODO）。 */
	public String baselineSnapshot = "{}";
}
