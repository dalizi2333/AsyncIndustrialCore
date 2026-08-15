// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;

/**
 * 输出侧端口：从机器拉取成果并按目标需求推送。
 */
public interface AicOutputPort {
	/** 当前目标能否接受该成果。 */
	boolean canAccept(AicItemStack result);

	/** 推送成果，返回实际写入的数量。 */
	int pushResult(AicItemStack result);
}
