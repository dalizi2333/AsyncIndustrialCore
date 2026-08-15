// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

/**
 * 统一存储/转移句柄，形状与 NeoForge {@code ResourceHandler} 对齐。
 *
 * <p>Adapter 把 ITEM/FLUID/ENERGY/CHEMICAL/EU/MANA 等实际能力统一包装成本接口；
 * AIC 机器与端口不感知具体管道 mod。</p>
 */
public interface AicResourceHandler {
	/** 槽位/通道数量。 */
	int size();

	/** 读取索引处的资源（可能为空）。 */
	AicResource getResource(int index);

	/** 索引处资源数量。 */
	long getAmount(int index);

	/** 索引处对给定资源的容量；未知资源返回 0。 */
	long getCapacity(int index, AicResource resource);

	/** 索引处是否接受给定资源。 */
	boolean isValid(int index, AicResource resource);

	/**
	 * 插入资源，返回未插入的余量。
	 *
	 * @param transaction 模拟或执行事务；模拟时不得产生实际变更
	 */
	long insert(int index, AicResource resource, long amount, AicTransaction transaction);

	/**
	 * 提取资源，返回实际提取的资源（数量为 0 表示无法提取）。
	 *
	 * @param transaction 模拟或执行事务；模拟时不得产生实际变更
	 */
	AicResource extract(int index, AicResource resource, long amount, AicTransaction transaction);
}
