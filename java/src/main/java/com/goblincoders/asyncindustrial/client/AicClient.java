// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.client;

import com.goblincoders.asyncindustrial.registry.AicBlockEntityTypes;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.visualization.SimpleBlockEntityVisualizer;
import net.minecraft.resources.Identifier;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * AIC 客户端装配。
 *
 * <p>{@link #FURNACE_FAN} 以静态字段形式尽早创建，确保在
 * {@code ModelEvent.RegisterStandalone} 触发前进入 Flywheel 的
 * {@code PartialModel.all()}，从而被烘焙为独立模型。</p>
 */
public final class AicClient {
	/** 顶部鼓风机风扇（可动部件），枢轴 (8, 14, 8)，绕 Y 轴旋转。 */
	public static final PartialModel FURNACE_FAN =
			PartialModel.of(Identifier.fromNamespaceAndPath("asyncindustrial", "block/furnace_fan"));

	public static void onClientSetup(FMLClientSetupEvent event) {
		SimpleBlockEntityVisualizer.builder(AicBlockEntityTypes.FURNACE.get())
				.factory(FurnaceFanVisual::new)
				.apply();
	}

	private AicClient() {
	}
}
