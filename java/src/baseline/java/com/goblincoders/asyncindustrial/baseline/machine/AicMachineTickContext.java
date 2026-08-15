// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicBlockPos;
import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import com.goblincoders.asyncindustrial.baseline.AicServerLevel;

import java.util.Objects;

/**
 * 一次服务端 tick 的全部上下文：世界、位置、方块状态、机器状态与 1:1 端口。
 */
public record AicMachineTickContext(
		AicServerLevel level,
		AicBlockPos pos,
		AicBlockState state,
		AicMachineState machine,
		AicInputPort input,
		AicFuelPort fuel,
		AicOutputPort output) {
	public AicMachineTickContext {
		Objects.requireNonNull(level, "level");
		Objects.requireNonNull(pos, "pos");
		Objects.requireNonNull(state, "state");
		Objects.requireNonNull(machine, "machine");
		Objects.requireNonNull(input, "input");
		Objects.requireNonNull(fuel, "fuel");
		Objects.requireNonNull(output, "output");
	}
}
