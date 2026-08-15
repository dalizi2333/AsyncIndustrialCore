// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;

import java.util.Objects;

/**
 * 语言中立的配方表示：单输入、单输出、处理时长。
 *
 * <p>只覆盖 Baseline 核心机器逻辑所需语义；多输入/流体/概率输出等复杂配方
 * 由 Adapter 按 {@code AicRecipeLookup} 自行适配。</p>
 */
public record AicRecipe(
		AicIdentifier id,
		AicIdentifier type,
		AicItemStack input,
		AicItemStack result,
		int processingTime) {
	public AicRecipe {
		Objects.requireNonNull(id, "id");
		Objects.requireNonNull(type, "type");
		Objects.requireNonNull(input, "input");
		Objects.requireNonNull(result, "result");
		if (input.isEmpty()) {
			throw new IllegalArgumentException("配方输入不能为空: " + id);
		}
		if (result.isEmpty()) {
			throw new IllegalArgumentException("配方输出不能为空: " + id);
		}
		if (processingTime <= 0) {
			throw new IllegalArgumentException("processingTime 必须为正: " + processingTime);
		}
	}
}
