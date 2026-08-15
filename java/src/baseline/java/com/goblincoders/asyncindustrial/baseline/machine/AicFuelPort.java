// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicFuelProvider;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;

/**
 * 燃料/能量端口：可被多台机器共享。
 *
 * <p>物品燃料视图：{@link #consumeFuel(int)} 返回实际消耗的燃料栈，
 * 容器类残留物（桶等）由具体端口实现处理。</p>
 */
public interface AicFuelPort {
	/** 查看当前燃料（不消耗）。 */
	AicItemStack peekFuel();

	/** 消耗最多 {@code amount} 个燃料，返回实际消耗的燃料栈。 */
	AicItemStack consumeFuel(int amount);

	/** 当前燃料在给定燃料数值下的燃烧时长；无燃料返回 0。 */
	default int getBurnDuration(AicFuelProvider provider) {
		AicItemStack fuel = peekFuel();
		return fuel.isEmpty() ? 0 : provider.getBurnDuration(fuel);
	}

	/** 有可消耗燃料。 */
	default boolean hasFuel() {
		return !peekFuel().isEmpty();
	}

	/**
	 * 条件替换燃料（如湿海绵 + 桶 → 水桶）。
	 * 默认实现不支持，返回 {@code false}；适配层端口可覆写。
	 */
	default boolean tryReplaceFuel(AicItemStack expected, AicItemStack replacement) {
		return false;
	}
}
