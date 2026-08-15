// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.machine.AicMachineState;

/**
 * 强化熔炉纯数据状态：兼容旧数据模型（litTime、cookingProgress、
 * cookingTotalTime），并继承通用机器状态（进度/配方/速度）。
 *
 * <p>Adapter 负责与 MC {@code ContainerData} / {@code CompoundTag} 互转。</p>
 */
public final class AicFurnaceState extends AicMachineState {
	private int litTime;
	private int litDuration;
	private int cookingProgress;
	private int cookingTotalTime;

	public boolean isLit() {
		return litTime > 0;
	}

	public int getLitTime() {
		return litTime;
	}

	public void setLitTime(int litTime) {
		this.litTime = Math.max(0, litTime);
	}

	public int getLitDuration() {
		return litDuration;
	}

	public void setLitDuration(int litDuration) {
		this.litDuration = Math.max(0, litDuration);
	}

	public int getCookingProgress() {
		return cookingProgress;
	}

	public void setCookingProgress(int cookingProgress) {
		this.cookingProgress = Math.max(0, cookingProgress);
	}

	public int getCookingTotalTime() {
		return cookingTotalTime;
	}

	public void setCookingTotalTime(int cookingTotalTime) {
		this.cookingTotalTime = Math.max(0, cookingTotalTime);
	}

	/** 把通用机器进度与熔炉进度镜像（Baseline 契约与旧数据模型一致）。 */
	public void mirrorMachineProgress() {
		setProgress(cookingProgress);
		setTotalProgress(cookingTotalTime);
		setCanWork(cookingProgress > 0);
	}

	public void reset() {
		litTime = 0;
		litDuration = 0;
		cookingProgress = 0;
		cookingTotalTime = 0;
		super.reset();
	}
}
