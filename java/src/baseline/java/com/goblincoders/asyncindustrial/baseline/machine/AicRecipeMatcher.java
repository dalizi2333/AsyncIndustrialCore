// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.AicServerLevel;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * 输入侧配方匹配器：尝试匹配并返回“工作”（命中配方）。
 *
 * <p>机器定义声明配方类型列表后，匹配器按列表顺序回退查找
 * （强化熔炉即 smelting → blasting → smoking）。</p>
 */
public final class AicRecipeMatcher {
	private AicRecipeMatcher() {
	}

	/** 对单个查找器尝试匹配。 */
	public static Optional<AicRecipe> tryMatchRecipe(AicRecipeLookup lookup, AicItemStack input) {
		if (lookup == null || input == null || input.isEmpty()) {
			return Optional.empty();
		}
		return Optional.ofNullable(lookup.findRecipe(input));
	}

	/** 按机器定义声明的配方类型顺序回退匹配，先命中先用。 */
	public static Optional<AicRecipe> tryMatchRecipe(AicServerLevel level, List<AicIdentifier> recipeTypes, AicItemStack input) {
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(recipeTypes, "recipeTypes");
		for (AicIdentifier recipeType : recipeTypes) {
			AicRecipe recipe = level.recipeLookup(recipeType).findRecipe(input);
			if (recipe != null) {
				return Optional.of(recipe);
			}
		}
		return Optional.empty();
	}
}
