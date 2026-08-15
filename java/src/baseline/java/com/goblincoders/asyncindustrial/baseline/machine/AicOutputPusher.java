// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;

import java.util.Objects;

/**
 * 输出侧成果推送器：从机器拉取成果并写入目标端口。
 */
public final class AicOutputPusher {
	private AicOutputPusher() {
	}

	/**
	 * 把配方成果推送到输出端口。
	 *
	 * @return 实际写入的数量；0 表示端口当前无法接受
	 */
	public static int pushResult(AicOutputPort output, AicRecipe recipe) {
		Objects.requireNonNull(output, "output");
		Objects.requireNonNull(recipe, "recipe");
		AicItemStack result = recipe.result();
		if (!output.canAccept(result)) {
			return 0;
		}
		return output.pushResult(result);
	}
}
