// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import java.util.function.Consumer;

/**
 * 已注册配置项的只读/可写视图。
 *
 * <p>附属 mod 通过本接口读取/设置配置并订阅变更；具体值类型为 JDK 类型
 * （{@code Boolean/Integer/Long/Double/String/List/Map} 等），不泄漏
 * Baseline 内部类。</p>
 */
public interface AicConfigValueView {
	/** 配置项 id（{@code namespace:path}）。 */
	String id();

	AicConfigType type();

	Object defaultValue();

	Object get();

	void set(Object value);

	/** 订阅变更；监听器在配置真正发生变化时触发。 */
	void listen(Consumer<AicConfigChange> listener);
}
