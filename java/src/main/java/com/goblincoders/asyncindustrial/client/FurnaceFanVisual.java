// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.client;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.goblincoders.asyncindustrial.blockentity.AicFurnaceBlockEntity;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.world.level.block.AbstractFurnaceBlock;

/**
 * 强化熔炉的顶部鼓风机风扇 visual（模式对齐 Flywheel testModelMod）。
 *
 * <p>调试阶段行为：点燃时按固定转速（1 转/秒）绕 Y 轴旋转，熄灭时静止；
 * 正式版将改为按 .NET 后端上报的处理进度调速。</p>
 *
 * <p>风扇几何为独立 partial model（{@code block/furnace_fan}），
 * 枢轴 (8, 14, 8) 即块空间 (0.5, 0.875, 0.5)。</p>
 */
public class FurnaceFanVisual extends AbstractBlockEntityVisual<AicFurnaceBlockEntity> implements SimpleDynamicVisual {
	/** 固定转速：2 转/秒 = 2π * 2 / 20 tick。 */
	private static final float SPEED = (float) (Math.PI * 4.0 / 20.0);
	private static final float PIVOT_X = 0.5F;
	private static final float PIVOT_Y = 14F / 16F;
	private static final float PIVOT_Z = 0.5F;

	private final TransformedInstance instance;

	/** 静态初始角 45°：熄灭时叶片错开顶面十字格栅，落在四个开放象限可见。 */
	private float angle = (float) (Math.PI / 4);
	private float lastTime = -1F;

	public FurnaceFanVisual(dev.engine_room.flywheel.api.visualization.VisualizationContext ctx,
			AicFurnaceBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		instance = instancerProvider()
				.instancer(InstanceTypes.TRANSFORMED, Models.partial(AicClient.FURNACE_FAN))
				.createInstance();
	}

	@Override
	public void beginFrame(Context ctx) {
		float time = level.getGameTime() + ctx.partialTick();
		if (lastTime >= 0F && blockState.getValue(AbstractFurnaceBlock.LIT)) {
			angle += (time - lastTime) * SPEED;
		}
		lastTime = time;

		instance.setIdentityTransform()
				.translate(visualPos.getX(), visualPos.getY(), visualPos.getZ())
				.translate(PIVOT_X, PIVOT_Y, PIVOT_Z)
				.rotateY(angle)
				.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z)
				.setChanged();
	}

	@Override
	public void updateLight(float partialTick) {
		relight(instance);
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(instance);
	}

	@Override
	protected void _delete() {
		instance.delete();
	}
}
