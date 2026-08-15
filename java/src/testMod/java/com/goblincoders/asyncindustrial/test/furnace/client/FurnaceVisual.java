// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace.client;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.test.furnace.AicFurnaceBlockEntity;
import com.goblincoders.asyncindustrial.test.furnace.AicFurnaceDefinition;
import com.goblincoders.asyncindustrial.test.furnace.AicFurnaceVisualState;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.model.Model;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.transform.Rotate;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.AbstractFurnaceBlock;

/**
 * 强化熔炉整体 visual：主体与顶部鼓风机风扇均由 Flywheel 实例化渲染。
 *
 * <p>视觉描述全部来自 {@link AicFurnaceDefinition} 的视觉元数据；状态来源为
 * {@link AicFurnaceVisualState}（Baseline 视觉状态契约）。</p>
 */
public class FurnaceVisual extends AbstractBlockEntityVisual<AicFurnaceBlockEntity> implements SimpleDynamicVisual {
	private static final float SPEED = (float) AicFurnaceDefinition.visual().fanSpeedRadiansPerTick();
	private static final float PIVOT_X = (float) AicFurnaceDefinition.visual().fanPivotX();
	private static final float PIVOT_Y = (float) AicFurnaceDefinition.visual().fanPivotY();
	private static final float PIVOT_Z = (float) AicFurnaceDefinition.visual().fanPivotZ();

	private final Direction facing;

	private final TransformedInstance body;
	private boolean litState;
	private final TransformedInstance fan;

	/** 静态初始角 45°：熄灭时叶片错开顶面十字格栅，落在四个开放象限可见。 */
	private float angle = (float) (Math.PI / 4);
	private float lastTime = -1F;

	public FurnaceVisual(VisualizationContext ctx, AicFurnaceBlockEntity blockEntity, float partialTick) {
		super(ctx, blockEntity, partialTick);
		facing = blockState.getValue(AbstractFurnaceBlock.FACING);
		litState = blockState.getValue(AbstractFurnaceBlock.LIT);

		body = instancerProvider()
				.instancer(InstanceTypes.TRANSFORMED, bodyModel(litState))
				.createInstance();
		applyBodyPose();

		fan = instancerProvider()
				.instancer(InstanceTypes.TRANSFORMED, Models.partial(AicFurnaceClient.FURNACE_FAN))
				.createInstance();
	}

	/** 主体 pose：facing 旋转绕方块中心，使用 Flywheel 的 blockstate 语义旋转。 */
	private void applyBodyPose() {
		body.setIdentityTransform()
				.translate(visualPos.getX(), visualPos.getY(), visualPos.getZ())
				.translate(0.5, 0.5, 0.5)
				.rotateToFace(facing)
				.translate(-0.5, -0.5, -0.5)
				.setChanged();
	}

	/** 视觉状态走 Baseline 契约；LIT 以 blockState 为权威（客户端 furnaceState 不随 dataAccess 同步）。 */
	private com.goblincoders.asyncindustrial.baseline.render.AicMachineVisualState visualState(float fanAngle) {
		return AicFurnaceVisualState.from(blockEntity.furnaceState(), AicIdentifierMappings.toAic(facing), fanAngle)
				.withLit(blockEntity.getBlockState().getValue(AbstractFurnaceBlock.LIT));
	}

	@Override
	public void beginFrame(Context ctx) {
		float time = level.getGameTime() + ctx.partialTick();
		if (lastTime >= 0F && visualState(angle).lit()) {
			angle += (time - lastTime) * SPEED;
		}
		lastTime = time;

		fan.setIdentityTransform()
				.translate(visualPos.getX(), visualPos.getY(), visualPos.getZ())
				.translate(PIVOT_X, PIVOT_Y, PIVOT_Z)
				.rotateY(angle)
				.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z)
				.setChanged();
	}

	@Override
	public void update(float partialTick) {
		boolean lit = visualState(angle).lit();
		if (lit != litState) {
			litState = lit;
			// stealInstance：把 body 迁移到新模型 instancer，避免删建抖动
			instancerProvider()
					.instancer(InstanceTypes.TRANSFORMED, bodyModel(litState))
					.stealInstance(body);
		}
	}

	@Override
	public void updateLight(float partialTick) {
		// 完整方块自身位置被光引擎判定为遮挡，须取 6 个面外侧 + 自身的最大光照
		FlatLit.relight(computeSurfaceLight(), body, fan);
	}

	private int computeSurfaceLight() {
		int best = LevelRenderer.getLightCoords(level, pos);
		for (Direction dir : Direction.values()) {
			best = Math.max(best, LevelRenderer.getLightCoords(level, pos.relative(dir)));
		}
		return best;
	}

	@Override
	public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
		consumer.accept(body);
		consumer.accept(fan);
	}

	@Override
	protected void _delete() {
		body.delete();
		fan.delete();
	}

	/** 按 LIT 选主体模型（facing 旋转在实例 pose 应用）。 */
	private static Model bodyModel(boolean lit) {
		return Models.partial(lit ? AicFurnaceClient.FURNACE_ON : AicFurnaceClient.FURNACE);
	}



}
