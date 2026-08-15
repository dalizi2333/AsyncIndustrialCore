// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import java.util.Objects;

/**
 * 不可变方块坐标抽象；适配层翻译为 Minecraft {@code BlockPos}。
 */
public record AicBlockPos(int x, int y, int z) {
	public static AicBlockPos of(int x, int y, int z) {
		return new AicBlockPos(x, y, z);
	}

	/** 返回相对给定朝向偏移一格的坐标。 */
	public AicBlockPos relative(AicDirection direction) {
		Objects.requireNonNull(direction, "direction");
		return new AicBlockPos(x + direction.stepX(), y + direction.stepY(), z + direction.stepZ());
	}
}
