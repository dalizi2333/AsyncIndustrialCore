// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Objects;

/**
 * 机器状态持有者（与容器解耦）。
 *
 * <p>逆位机器原则：机器本身只保存“是否可以工作 / 工作到了哪个程度 /
 * 可以怎么工作”，槽位与物流由端口负责。具体机器可继承本类扩展自己的
 * 纯数据状态（如 {@code AicFurnaceState} 增加 litTime）。</p>
 */
public class AicMachineState {
	private boolean canWork;
	private int progress;
	private int totalProgress;
	private float speedMultiplier = 1.0F;
	private AicIdentifier activeRecipe;

	public boolean canWork() {
		return canWork;
	}

	public void setCanWork(boolean canWork) {
		this.canWork = canWork;
	}

	public int getProgress() {
		return progress;
	}

	public void setProgress(int progress) {
		if (progress < 0) {
			throw new IllegalArgumentException("progress 不能为负: " + progress);
		}
		this.progress = progress;
	}

	public int getTotalProgress() {
		return totalProgress;
	}

	public void setTotalProgress(int totalProgress) {
		if (totalProgress < 0) {
			throw new IllegalArgumentException("totalProgress 不能为负: " + totalProgress);
		}
		this.totalProgress = totalProgress;
	}

	/** 进度比例 {@code [0,1]}；总进度为 0 时返回 0。 */
	public float progressRatio() {
		return totalProgress <= 0 ? 0.0F : Math.min(1.0F, (float) progress / totalProgress);
	}

	public AicIdentifier getActiveRecipe() {
		return activeRecipe;
	}

	public void setActiveRecipe(AicIdentifier activeRecipe) {
		this.activeRecipe = activeRecipe;
	}

	public float getSpeedMultiplier() {
		return speedMultiplier;
	}

	public void setSpeedMultiplier(float speedMultiplier) {
		if (speedMultiplier < 0.0F || !Float.isFinite(speedMultiplier)) {
			throw new IllegalArgumentException("speedMultiplier 非法: " + speedMultiplier);
		}
		this.speedMultiplier = speedMultiplier;
	}

	/** 按速度倍率推进进度，返回是否完成。 */
	public boolean advance(int deltaTicks) {
		if (deltaTicks < 0) {
			throw new IllegalArgumentException("deltaTicks 不能为负: " + deltaTicks);
		}
		if (totalProgress <= 0) {
			return false;
		}
		progress = (int) Math.min(totalProgress, progress + deltaTicks * speedMultiplier);
		return progress >= totalProgress;
	}

	/** 清零进度并移除当前配方。 */
	public void reset() {
		progress = 0;
		totalProgress = 0;
		activeRecipe = null;
		canWork = false;
	}

	@Override
	public String toString() {
		return "AicMachineState[canWork=" + canWork + ", progress=" + progress + "/" + totalProgress
				+ ", speed=" + speedMultiplier + ", recipe=" + Objects.toString(activeRecipe, "none") + "]";
	}
}
