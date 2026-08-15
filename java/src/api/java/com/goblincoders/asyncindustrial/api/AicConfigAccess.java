// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import java.util.Optional;
import java.util.Set;

/**
 * 配置注册/读取的反射式 API 表面。
 *
 * <p>内部通过反射访问 Baseline 配置管理器，因此本 source set 不 import
 * 任何 {@code baseline} 内部类，可单独打包。Baseline 不可用时所有方法
 * 抛出 {@link AicApiException}。</p>
 */
public interface AicConfigAccess {
	static AicConfigAccess instance() {
		return AicConfigAccessImpl.INSTANCE;
	}

	/** 运行环境是否提供配置管理（Baseline + Adapter 桥）。 */
	boolean isAvailable();

	/** 当前已注册配置项 id 集合。 */
	Set<String> ids();

	/** 按 id 读取配置项视图。 */
	Optional<AicConfigValueView> get(String id);

	/**
	 * 注册配置项。
	 *
	 * @param categoryId   分类 id（{@code namespace:path}）
	 * @param valueId      配置项 id（{@code namespace:path}）
	 * @param type         配置值类型
	 * @param defaultValue 默认值（必须为 {@code type} 对应的 JDK 类型）
	 */
	AicConfigValueView register(String categoryId, String valueId, AicConfigType type, Object defaultValue);
}
