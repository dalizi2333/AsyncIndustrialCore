// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/** 数据组件注册镜像条目。 */
public record AicDataComponentInfo(AicIdentifier id) {
	public AicDataComponentInfo {
		Objects.requireNonNull(id, "id");
	}
}
