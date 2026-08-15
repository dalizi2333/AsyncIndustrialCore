// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.render;

import com.goblincoders.asyncindustrial.baseline.AicDirection;

import java.util.Objects;

/**
 * 通用机器视觉状态：facing、lit、fanAngle、进度等。
 *
 * <p>具体机器（如强化熔炉）可在示例/测试源集定义更细的状态类型，
 * Adapter 把本状态转成 Flywheel 实例 pose。</p>
 */
public final class AicMachineVisualState {
	private final AicDirection facing;
	private final boolean lit;
	private final double fanAngle;
	private final float progress;
	private final float speedMultiplier;

	private AicMachineVisualState(AicDirection facing, boolean lit, double fanAngle, float progress, float speedMultiplier) {
		this.facing = Objects.requireNonNull(facing, "facing");
		this.lit = lit;
		this.fanAngle = fanAngle;
		this.progress = progress;
		this.speedMultiplier = speedMultiplier;
	}

	public static AicMachineVisualState of(AicDirection facing) {
		return new AicMachineVisualState(facing, false, 0.0, 0.0F, 1.0F);
	}

	public AicDirection facing() {
		return facing;
	}

	public boolean lit() {
		return lit;
	}

	/** 风扇/动态部件角度（弧度）。 */
	public double fanAngle() {
		return fanAngle;
	}

	/** 处理进度 {@code [0,1]}。 */
	public float progress() {
		return progress;
	}

	public float speedMultiplier() {
		return speedMultiplier;
	}

	public AicMachineVisualState withLit(boolean newLit) {
		return new AicMachineVisualState(facing, newLit, fanAngle, progress, speedMultiplier);
	}

	public AicMachineVisualState withFanAngle(double newFanAngle) {
		return new AicMachineVisualState(facing, lit, newFanAngle, progress, speedMultiplier);
	}

	public AicMachineVisualState withProgress(float newProgress, float newSpeedMultiplier) {
		if (newProgress < 0.0F || newProgress > 1.0F) {
			throw new IllegalArgumentException("progress 必须在 0..1: " + newProgress);
		}
		return new AicMachineVisualState(facing, lit, fanAngle, newProgress, newSpeedMultiplier);
	}
}
