// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.client;

import java.util.function.Consumer;

import org.jetbrains.annotations.Nullable;

import com.goblincoders.asyncindustrial.blockentity.AicFurnaceBlockEntity;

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
 * 强化熔炉整体 visual：主体（外壳/内衬/腔壁）与顶部鼓风机风扇均由 Flywheel 实例化渲染。
 *
 * <p>渲染接管（实验分支）：blockstate 模型已改为空模型（{@code block/empty}），
 * 原版区块渲染不产生网格；本 visual 按 blockstate 语义应用 facing 旋转
 * （与 blockstate JSON 的 y 旋转一致），按 LIT 切换 {@link AicClient#FURNACE} /
 * {@link AicClient#FURNACE_ON} 两套纹理。</p>
 *
 * <p>facing 旋转在实例 pose 上应用（绕方块中心 rotateY），而非模型烘焙变换：
 * 26.1.2 分支的 {@code BakedModelBufferer} 不应用 poseStack（API 兼容保留），
 * {@code Models.partial(partial, key, transformer)} 的变换实际不生效。</p>
 *
 * <p>LIT 切换经 {@link AicFurnaceBlockEntity#setBlockState} 上报
 * {@code VisualizationHelper.queueUpdate} 触发 {@link #update}，用
 * {@code instancer.stealInstance} 迁移到新模型 instancer（避免删建抖动）。</p>
 *
 * <p>调试阶段行为：点燃时风扇按固定转速（2 转/秒）绕 Y 轴旋转，熄灭时静止；
 * 正式版将改为按 .NET 后端上报的处理进度调速。</p>
 *
 * <p>风扇几何为独立 partial model（{@code block/furnace_fan}），
 * 枢轴 (8, 14, 8) 即块空间 (0.5, 0.875, 0.5)。</p>
 */
public class FurnaceVisual extends AbstractBlockEntityVisual<AicFurnaceBlockEntity> implements SimpleDynamicVisual {
	/** 固定转速：2 转/秒 = 2π * 2 / 20 tick。 */
	private static final float SPEED = (float) (Math.PI * 4.0 / 20.0);
	private static final float PIVOT_X = 0.5F;
	private static final float PIVOT_Y = 14F / 16F;
	private static final float PIVOT_Z = 0.5F;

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
				.instancer(InstanceTypes.TRANSFORMED, Models.partial(AicClient.FURNACE_FAN))
				.createInstance();
	}

	/** 主体 pose：facing 旋转绕方块中心。必须用 {@link Rotate#rotateToFace} 的 blockstate 语义
	 * （north=0, west=90, east=270）：手写镜像角（east=90/west=270）会使东西朝向下
	 * 模型正面与 FACING 相反，火焰粒子（FACING 侧）看起来跑到模型背面。 */
	private void applyBodyPose() {
		body.setIdentityTransform()
				.translate(visualPos.getX(), visualPos.getY(), visualPos.getZ())
				.translate(0.5, 0.5, 0.5)
				.rotateToFace(facing)
				.translate(-0.5, -0.5, -0.5)
				.setChanged();
	}

	@Override
	public void beginFrame(Context ctx) {
		float time = level.getGameTime() + ctx.partialTick();
		if (lastTime >= 0F && blockEntity.getBlockState().getValue(AbstractFurnaceBlock.LIT)) {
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
		boolean lit = blockEntity.getBlockState().getValue(AbstractFurnaceBlock.LIT);
		if (lit != litState) {
			litState = lit;
			// stealInstance：把 body 迁移到新模型 instancer，避免删建抖动（pose/光照字段保留）
			instancerProvider()
					.instancer(InstanceTypes.TRANSFORMED, bodyModel(litState))
					.stealInstance(body);
		}
	}

	@Override
	public void updateLight(float partialTick) {
		// 完整方块自身位置被光引擎判定为遮挡（sky=0），须取 6 个面外侧 + 自身的最大光照
		// 近似原版的表面光照语义（原版逐面采样面外位置）。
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

	/** 按 LIT 选主体模型（facing 旋转在实例 pose 应用，见类注释）。 */
	private static Model bodyModel(boolean lit) {
		return Models.partial(lit ? AicClient.FURNACE_ON : AicClient.FURNACE);
	}

}
