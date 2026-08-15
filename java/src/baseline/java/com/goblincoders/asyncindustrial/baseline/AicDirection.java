// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

/**
 * 六个方块朝向抽象；适配层翻译为 Minecraft {@code Direction}。
 */
public enum AicDirection {
	DOWN(0, -1, 0, Axis.Y),
	UP(0, 1, 0, Axis.Y),
	NORTH(0, 0, -1, Axis.Z),
	SOUTH(0, 0, 1, Axis.Z),
	WEST(-1, 0, 0, Axis.X),
	EAST(1, 0, 0, Axis.X);

	/** 方向所在坐标轴。 */
	public enum Axis {
		X,
		Y,
		Z,
	}

	private final int stepX;
	private final int stepY;
	private final int stepZ;
	private final Axis axis;

	AicDirection(int stepX, int stepY, int stepZ, Axis axis) {
		this.stepX = stepX;
		this.stepY = stepY;
		this.stepZ = stepZ;
		this.axis = axis;
	}

	public Axis axis() {
		return axis;
	}

	public int stepX() {
		return stepX;
	}

	public int stepY() {
		return stepY;
	}

	public int stepZ() {
		return stepZ;
	}

	public AicDirection opposite() {
		return switch (this) {
			case DOWN -> UP;
			case UP -> DOWN;
			case NORTH -> SOUTH;
			case SOUTH -> NORTH;
			case WEST -> EAST;
			case EAST -> WEST;
		};
	}
}
