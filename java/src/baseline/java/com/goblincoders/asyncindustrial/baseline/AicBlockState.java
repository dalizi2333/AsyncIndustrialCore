// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import java.util.Objects;

/**
 * 机器相关方块状态抽象：只暴露 {@code facing} / {@code lit} 等机器属性。
 *
 * <p>适配层从 Minecraft {@code BlockState} 读取 FACING/LIT 并构造本对象；
 * 本对象不可变，状态切换产生新实例。</p>
 */
public final class AicBlockState {
	private static final AicBlockState DEFAULT = new AicBlockState(AicDirection.NORTH, false);

	private final AicDirection facing;
	private final boolean lit;

	private AicBlockState(AicDirection facing, boolean lit) {
		this.facing = Objects.requireNonNull(facing, "facing");
		this.lit = lit;
	}

	public static AicBlockState of(AicDirection facing) {
		return new AicBlockState(facing, false);
	}

	public static AicBlockState of(AicDirection facing, boolean lit) {
		return new AicBlockState(facing, lit);
	}

	public static AicBlockState defaultValue() {
		return DEFAULT;
	}

	public AicDirection facing() {
		return facing;
	}

	public boolean lit() {
		return lit;
	}

	public AicBlockState withFacing(AicDirection newFacing) {
		return newFacing.equals(facing) ? this : new AicBlockState(newFacing, lit);
	}

	public AicBlockState withLit(boolean newLit) {
		return newLit == lit ? this : new AicBlockState(facing, newLit);
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AicBlockState that)) {
			return false;
		}
		return lit == that.lit && facing == that.facing;
	}

	@Override
	public int hashCode() {
		return 31 * facing.hashCode() + Boolean.hashCode(lit);
	}

	@Override
	public String toString() {
		return "AicBlockState[facing=" + facing + ", lit=" + lit + "]";
	}
}
