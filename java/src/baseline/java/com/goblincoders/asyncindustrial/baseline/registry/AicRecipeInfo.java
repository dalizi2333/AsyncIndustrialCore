// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/** 配方注册镜像条目。 */
public record AicRecipeInfo(AicIdentifier id, AicIdentifier recipeType, int processingTime) {
	public AicRecipeInfo {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(recipeType, "recipeType");
		if (processingTime < 0) {
			throw new IllegalArgumentException("processingTime 不能为负: " + processingTime);
		}
	}
}
