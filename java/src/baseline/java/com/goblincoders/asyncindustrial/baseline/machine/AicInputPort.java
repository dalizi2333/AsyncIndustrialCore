// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;

import java.util.Optional;

/**
 * 输入侧端口：尝试配方匹配并把“工作”推送给机器。
 *
 * <p>端口不绑定具体资源种类（{@code ITEM} / {@code FLUID} / {@code ENERGY} …），
 * 具体机器通过 {@link AicMachineDefinition} 声明接受哪些资源类型。本接口是
 * 物品粒度的最小视图，通用资源句柄见 {@code baseline.resource} 包。</p>
 */
public interface AicInputPort {
	/** 查看当前输入（不消耗）。 */
	AicItemStack peekInput();

	/** 提取最多 {@code amount} 个输入，返回实际提取的物品栈。 */
	AicItemStack extractInput(int amount);

	/** 用给定查找器尝试匹配配方。 */
	default Optional<AicRecipe> tryMatchRecipe(AicRecipeLookup lookup) {
		return AicRecipeMatcher.tryMatchRecipe(lookup, peekInput());
	}
}
