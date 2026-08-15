// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace.client;

import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.test.furnace.AicFurnaceDefinition;
import com.goblincoders.asyncindustrial.test.furnace.AicFurnaceMachineAdapter;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * 强化熔炉客户端装配（PartialModel + Flywheel visualizer）。
 *
 * <p>{@link #FURNACE} / {@link #FURNACE_ON} / {@link #FURNACE_FAN} 以静态字段
 * 形式尽早创建，确保在 {@code ModelEvent.RegisterStandalone} 触发前进入
 * Flywheel 的 {@code PartialModel.all()}。模型 id 全部来自
 * {@link AicFurnaceDefinition} 的视觉元数据。</p>
 */
public final class AicFurnaceClient {
	/** 熔炉主体（熄灭态）。 */
	public static final PartialModel FURNACE =
			PartialModel.of(AicIdentifierMappings.toMc(AicFurnaceDefinition.visual().bodyModel()));

	/** 熔炉主体（点燃态），仅纹理差异。 */
	public static final PartialModel FURNACE_ON =
			PartialModel.of(AicIdentifierMappings.toMc(AicFurnaceDefinition.visual().litBodyModel()));

	/** 顶部鼓风机风扇（可动部件）。 */
	public static final PartialModel FURNACE_FAN =
			PartialModel.of(AicIdentifierMappings.toMc(AicFurnaceDefinition.visual().fanModel()));

	public static void onClientSetup(FMLClientSetupEvent event) {
		SimpleBlockEntityVisualizer.builder(AicFurnaceMachineAdapter.furnaceEntityType())
				.factory(FurnaceVisual::new)
				.apply();
	}

	private AicFurnaceClient() {
	}
}
