// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;

/**
 * 配方查找器：按输入查找命中配方；未命中返回 {@code null}。
 *
 * <p>26.1.2 适配层映射到 {@code RecipeManager.CachedCheck}。</p>
 */
@FunctionalInterface
public interface AicRecipeLookup {
	AicRecipe findRecipe(AicItemStack input);
}
