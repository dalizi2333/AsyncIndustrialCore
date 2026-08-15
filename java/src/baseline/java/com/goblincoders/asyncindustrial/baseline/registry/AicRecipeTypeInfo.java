// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/** 配方类型注册镜像条目。 */
public record AicRecipeTypeInfo(AicIdentifier id) {
	public AicRecipeTypeInfo {
		Objects.requireNonNull(id, "id");
	}
}
