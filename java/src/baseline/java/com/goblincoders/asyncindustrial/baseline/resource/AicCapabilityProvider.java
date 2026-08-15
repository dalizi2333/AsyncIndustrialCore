// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import com.goblincoders.asyncindustrial.baseline.AicDirection;

import java.util.Optional;

/**
 * 机器/端口对外暴露能力。
 *
 * <p>适配层把 NeoForge {@code ICapabilityProvider} / 新版
 * {@code RegisterCapabilitiesEvent} 聚合映射到本接口。</p>
 */
public interface AicCapabilityProvider {
	/**
	 * 取得指定能力。
	 *
	 * @param side 访问面；{@code null} 表示不区分面
	 */
	<T> Optional<T> getCapability(AicCapability<T> capability, AicDirection side);
}
