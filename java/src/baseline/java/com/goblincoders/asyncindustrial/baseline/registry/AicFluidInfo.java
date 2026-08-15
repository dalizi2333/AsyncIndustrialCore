// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/** 流体注册镜像条目。 */
public record AicFluidInfo(AicIdentifier id, String displayName) {
	public AicFluidInfo {
		Objects.requireNonNull(id, "id");
		displayName = displayName != null ? displayName : id.path();
	}
}
