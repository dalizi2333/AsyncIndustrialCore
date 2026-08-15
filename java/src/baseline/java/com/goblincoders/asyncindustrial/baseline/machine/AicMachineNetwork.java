// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

/**
 * 多输入/输出/机器的连接网络（可选）。
 *
 * <p>逆位机器架构的最终形态：端口可同时服务多台机器。当前 Java 壳层的
 * 强化熔炉只做 1:1 端口接线，本接口仅预留契约，不在本次范围实现。</p>
 */
public interface AicMachineNetwork {
	/** 把输入端口接入指定机器。 */
	void connectInput(AicInputPort input, AicMachineState machine);

	/** 把输出端口接入指定机器。 */
	void connectOutput(AicOutputPort output, AicMachineState machine);

	/** 断开某机器与网络的全部连接。 */
	void disconnect(AicMachineState machine);
}
