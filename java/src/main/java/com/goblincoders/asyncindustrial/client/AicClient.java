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
 * <p>{@link #FURNACE} / {@link #FURNACE_ON} / {@link #FURNACE_FAN} 以静态字段形式尽早创建，
 * 确保在 {@code ModelEvent.RegisterStandalone} 触发前进入 Flywheel 的
 * {@code PartialModel.all()}，从而被烘焙为独立模型。</p>
 *
 * <p>渲染接管：熔炉主体与风扇全部由 Flywheel visual 渲染，blockstate 模型为空
 * （{@code block/empty}），原版区块渲染不产生网格。</p>
 */
public final class AicClient {
	/** 熔炉主体（熄灭态），含外壳/内衬/腔壁，facing 旋转由 visual 按 blockstate 语义应用。 */
	public static final PartialModel FURNACE =
			PartialModel.of(Identifier.fromNamespaceAndPath("asyncindustrial", "block/furnace"));

	/** 熔炉主体（点燃态），仅纹理差异（front/side 发光版）。 */
	public static final PartialModel FURNACE_ON =
			PartialModel.of(Identifier.fromNamespaceAndPath("asyncindustrial", "block/furnace_on"));

	/** 顶部鼓风机风扇（可动部件），枢轴 (8, 14, 8)，绕 Y 轴旋转。 */
	public static final PartialModel FURNACE_FAN =
			PartialModel.of(Identifier.fromNamespaceAndPath("asyncindustrial", "block/furnace_fan"));

	public static void onClientSetup(FMLClientSetupEvent event) {
		SimpleBlockEntityVisualizer.builder(AicBlockEntityTypes.FURNACE.get())
				.factory(FurnaceVisual::new)
				.apply();
	}

	private AicClient() {
	}
}
