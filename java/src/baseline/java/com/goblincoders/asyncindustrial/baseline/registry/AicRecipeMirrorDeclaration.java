// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/**
 * 声明某个配方类型/配方为镜像（Mirror）。
 *
 * <p>非镜像（权威）：以 TS 注册的为准，外部 JSON 修改不影响 AIC 逻辑。
 * 镜像：声明兼容原版/其他 mod 的配方，应注入配方完成事件并参与配方数据库
 * 重建（参考 GTCEu）。</p>
 *
 * @param recipeType 配方类型 id；{@code null} 时按 recipeId 精确声明单条配方
 * @param recipeId   配方 id；{@code null} 时按 recipeType 声明整个类型
 */
public record AicRecipeMirrorDeclaration(AicIdentifier recipeType, AicIdentifier recipeId) {
	public AicRecipeMirrorDeclaration {
		if (recipeType == null && recipeId == null) {
			throw new IllegalArgumentException("recipeType 与 recipeId 不能同时为空");
		}
	}

	public static AicRecipeMirrorDeclaration ofType(AicIdentifier recipeType) {
		return new AicRecipeMirrorDeclaration(Objects.requireNonNull(recipeType, "recipeType"), null);
	}

	public static AicRecipeMirrorDeclaration ofRecipe(AicIdentifier recipeId) {
		return new AicRecipeMirrorDeclaration(null, Objects.requireNonNull(recipeId, "recipeId"));
	}
}
