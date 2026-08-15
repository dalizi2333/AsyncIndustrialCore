// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.AicDirection;
import com.goblincoders.asyncindustrial.baseline.render.AicMachineVisualState;

/**
 * 具体熔炉视觉状态：从 {@link AicFurnaceState} 产出 Baseline 的
 * {@link AicMachineVisualState}（facing / lit / 风扇角度 / 进度）。
 */
public final class AicFurnaceVisualState {
	private AicFurnaceVisualState() {
	}

	public static AicMachineVisualState from(AicFurnaceState state, AicDirection facing, double fanAngle) {
		return AicMachineVisualState.of(facing)
				.withLit(state.isLit())
				.withFanAngle(fanAngle)
				.withProgress(state.progressRatio(), state.getSpeedMultiplier());
	}
}
