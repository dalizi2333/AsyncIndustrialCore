// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

/**
 * 燃料燃烧时长提供者。
 *
 * <p>26.1.2 适配层映射到 {@code FuelValues}；
 * 26.3 的 {@code getBurnDuration(ServerLevel, ItemStack)} 在 Adapter 中适配。</p>
 */
@FunctionalInterface
public interface AicFuelProvider {
	/** 返回燃料的燃烧时长（tick）；不可燃烧返回 0。 */
	int getBurnDuration(AicItemStack fuel);
}
