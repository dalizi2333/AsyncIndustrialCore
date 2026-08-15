// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition.AicBlockSpec;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition.AicCreativeTabSpec;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition.AicSoundSpec;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition.AicVisualSpec;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition.PortRole;
import com.goblincoders.asyncindustrial.baseline.resource.AicResourceType;

/**
 * ★ 强化熔炉的 {@link AicMachineDefinition}（Java 构造，未来可由 TS 产出）。
 *
 * <p>强化熔炉不是 Baseline 的一部分：它是示例/测试机器，用来验证框架本身
 * 能否支撑真实机器。端口、配方、渲染、行为全部声明在本定义里，Java 逻辑
 * （{@link AicFurnaceLogic}）只是该定义的执行实现。</p>
 */
public final class AicFurnaceDefinition {
	/** 机器 id。 */
	public static final AicIdentifier ID = AicIdentifier.of("furnace");

	/** 配方类型：smelting → blasting → smoking 顺序回退。 */
	public static final AicIdentifier SMELTING = AicIdentifier.of("minecraft", "smelting");
	public static final AicIdentifier BLASTING = AicIdentifier.of("minecraft", "blasting");
	public static final AicIdentifier SMOKING = AicIdentifier.of("minecraft", "smoking");

	/** 渲染模型（26.1.2 为 Identifier 语义的 partial model 路径）。 */
	public static final AicIdentifier BODY_MODEL = AicIdentifier.of("block/furnace");
	public static final AicIdentifier LIT_BODY_MODEL = AicIdentifier.of("block/furnace_on");
	public static final AicIdentifier FAN_MODEL = AicIdentifier.of("block/furnace_fan");

	/** 风扇枢轴（块空间 0.5, 14/16, 0.5），点燃时 2 转/秒。 */
	private static final double FAN_PIVOT_Y = 14.0 / 16.0;
	private static final double FAN_SPEED = Math.PI * 4.0 / 20.0;

	private static final AicMachineDefinition MACHINE = AicMachineDefinition.builder(ID)
			.defaultName("container.furnace")
			.block(AicBlockSpec.lit(ID, 15))
			.item()
			.creativeTab(AicCreativeTabSpec.of(AicIdentifier.of("tab"), "itemGroup.asyncindustrial", ID))
			.port(PortRole.INPUT, AicResourceType.ITEM)
			.port(PortRole.FUEL, AicResourceType.ITEM)
			.port(PortRole.OUTPUT, AicResourceType.ITEM)
			.recipeTypes(SMELTING, BLASTING, SMOKING)
			.behavior(AicFurnaceLogic.INSTANCE)
			.visual(AicVisualSpec.withFan(BODY_MODEL, LIT_BODY_MODEL, FAN_MODEL,
					0.5, FAN_PIVOT_Y, 0.5, FAN_SPEED))
			.sound(AicSoundSpec.none())
			.build();

	private AicFurnaceDefinition() {
	}

	public static AicMachineDefinition machine() {
		return MACHINE;
	}

	public static AicMachineDefinition.AicVisualSpec visual() {
		return MACHINE.visual();
	}
}
