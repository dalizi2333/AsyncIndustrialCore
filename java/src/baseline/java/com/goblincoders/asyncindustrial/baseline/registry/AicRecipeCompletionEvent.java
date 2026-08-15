// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/**
 * 配方完成事件（参考 GTCEu 的配方完成事件）。
 */
public record AicRecipeCompletionEvent(AicIdentifier recipeId, AicIdentifier recipeType, long tickTime) {
	public AicRecipeCompletionEvent {
		Objects.requireNonNull(recipeId, "recipeId");
		Objects.requireNonNull(recipeType, "recipeType");
	}
}
