// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeLookup;

/**
 * 服务端世界抽象：额外提供配方查找与燃料数值。
 *
 * <p>适配层翻译为 Minecraft {@code ServerLevel} 的 {@code RecipeManager} 与
 * {@code FuelValues}。</p>
 */
public interface AicServerLevel extends AicLevel {
	/** 按配方类型 id 取得配方查找器；未知类型返回空查找器。 */
	AicRecipeLookup recipeLookup(AicIdentifier recipeType);

	/** 服务端燃料数值（burn duration）。 */
	AicFuelProvider fuelValues();
}
