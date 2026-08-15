// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/** 物品注册镜像条目。 */
public record AicItemInfo(AicIdentifier id, String displayName) {
	public AicItemInfo {
		Objects.requireNonNull(id, "id");
		displayName = displayName != null ? displayName : id.path();
	}
}
