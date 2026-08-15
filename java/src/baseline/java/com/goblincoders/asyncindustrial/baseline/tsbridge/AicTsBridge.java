// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.tsbridge;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;

import java.util.Objects;

/**
 * TS Bridge 占位（未来 GraalJS wrapper）。
 *
 * <p>当前不实现：TS 定义机器的一等公民入口留待后续；本类只声明契约，
 * 调用即抛 {@link UnsupportedOperationException}。</p>
 */
public final class AicTsBridge {
	public static final AicTsBridge INSTANCE = new AicTsBridge();

	private AicTsBridge() {
	}

	public boolean isAvailable() {
		return false;
	}

	/** 读取/执行 TS 机器定义（暂不实现）。 */
	public AicMachineDefinition loadMachineDefinition(AicIdentifier id) {
		Objects.requireNonNull(id, "id");
		throw new UnsupportedOperationException("TS Bridge 尚未实现: " + id);
	}
}
