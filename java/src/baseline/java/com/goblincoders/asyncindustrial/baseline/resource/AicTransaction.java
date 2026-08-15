// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import java.util.Objects;

/**
 * 事务抽象：统一“模拟/执行/回滚”语义。
 *
 * <p>对应 NeoForge {@code TransactionContext}、Mekanism {@code Action}、
 * 旧版 {@code simulate} 布尔。Adapter 负责把本类型翻译为具体环境的事务。</p>
 */
public final class AicTransaction {
	/** 事务模式。 */
	public enum Mode {
		/** 只模拟，不产生实际变更。 */
		SIMULATE,
		/** 真实执行变更。 */
		EXECUTE,
	}

	/** 模拟事务单例。 */
	public static final AicTransaction SIMULATE = new AicTransaction(Mode.SIMULATE);
	/** 执行事务单例。 */
	public static final AicTransaction EXECUTE = new AicTransaction(Mode.EXECUTE);

	private final Mode mode;

	private AicTransaction(Mode mode) {
		this.mode = Objects.requireNonNull(mode, "mode");
	}

	public static AicTransaction of(Mode mode) {
		return mode == Mode.SIMULATE ? SIMULATE : EXECUTE;
	}

	public Mode mode() {
		return mode;
	}

	public boolean isSimulating() {
		return mode == Mode.SIMULATE;
	}

	public boolean isExecuting() {
		return mode == Mode.EXECUTE;
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof AicTransaction that && mode == that.mode;
	}

	@Override
	public int hashCode() {
		return mode.hashCode();
	}

	@Override
	public String toString() {
		return "AicTransaction[" + mode + "]";
	}
}
