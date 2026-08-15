// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.machine.AicFuelPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicInputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineTickContext;
import com.goblincoders.asyncindustrial.baseline.machine.AicOutputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipe;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

import java.util.EnumMap;

/**
 * 强化熔炉方块实体（testMod 示例机器，26.1.2 Adapter 类）。
 *
 * <p>持有 {@link AicFurnaceState}、{@link AicFurnaceLogic} 与一组 1:1 端口；
 * 把 MC {@code NonNullList<ItemStack>}、{@code dataAccess}、{@code RecipeManager}
 * 包装成 Baseline 端口接口。tick 完全委托 Baseline 逻辑。</p>
 *
 * <p>Capability：通过 NeoForge {@code Capabilities.Item.BLOCK} 暴露
 * {@code ResourceHandler<ItemResource>}。handler 按侧面区分并沿用原版熔炉
 * 槽位语义（输入槽开放、燃料槽只收燃料/桶、输出槽禁入；底面只允许从燃料槽
 * 取出桶类物品），避免自动化把任意物品塞进任意槽位。</p>
 */
public class AicFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
	private static final Component DEFAULT_NAME = Component.translatable("container.furnace");

	private final AicFurnaceState furnaceState = new AicFurnaceState();
	private final AicFurnacePorts ports = new AicFurnacePorts(this);
	// 非 final：原版 loadAdditional 会重建 items 列表，重载后必须重建能力句柄
	private final EnumMap<Direction, FurnaceItemHandler> itemHandlers = new EnumMap<>(Direction.class);
	private FurnaceItemHandler nullSideHandler;

	public AicFurnaceBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state, RecipeType.SMELTING);
		rebuildItemHandlers();
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		rebuildItemHandlers();
	}

	/** items 列表可能被父类替换，能力句柄必须重新包住当前列表。 */
	private void rebuildItemHandlers() {
		itemHandlers.clear();
		nullSideHandler = null;
	}

	public AicFurnaceState furnaceState() {
		return furnaceState;
	}

	public AicInputPort inputPort() {
		return ports;
	}

	public AicFuelPort fuelPort() {
		return ports;
	}

	public AicOutputPort outputPort() {
		return ports;
	}

	/** 按侧面取物品能力句柄（null 侧面单独缓存）。 */
	public ItemStacksResourceHandler itemHandler(Direction side) {
		if (side == null) {
			if (nullSideHandler == null) {
				nullSideHandler = new FurnaceItemHandler(null);
			}
			return nullSideHandler;
		}
		return itemHandlers.computeIfAbsent(side, FurnaceItemHandler::new);
	}

	NonNullList<ItemStack> items() {
		return this.items;
	}

	int maxStackSize() {
		return getMaxStackSize();
	}

	/** 26.1.2 的 {@code getBurnDuration(FuelValues, ItemStack)} 桥接为 Baseline 燃料接口。 */
	public int aicBurnDuration(ServerLevel level, AicItemStack fuel) {
		return getBurnDuration(level.fuelValues(), AicIdentifierMappings.toMc(fuel));
	}

	/** 配方完成回调接线：按 recipe id 找回 MC RecipeHolder 并 setRecipeUsed（追踪/成就链路）。 */
	public void markRecipeUsed(AicRecipe recipe) {
		if (level instanceof ServerLevel serverLevel) {
			ResourceKey<net.minecraft.world.item.crafting.Recipe<?>> key =
					ResourceKey.create(Registries.RECIPE, AicIdentifierMappings.toMc(recipe.id()));
			serverLevel.recipeAccess().byKey(key).ifPresent(this::setRecipeUsed);
		}
	}

	/** 从原版 ContainerData 读入纯数据状态（存档由原版字段承担）。 */
	public void syncStateFromData() {
		furnaceState.setLitTime(dataAccess.get(DATA_LIT_TIME));
		furnaceState.setLitDuration(dataAccess.get(DATA_LIT_DURATION));
		furnaceState.setCookingProgress(dataAccess.get(DATA_COOKING_PROGRESS));
		furnaceState.setCookingTotalTime(dataAccess.get(DATA_COOKING_TOTAL_TIME));
		furnaceState.mirrorMachineProgress();
	}

	/** 把 Baseline 纯数据状态写回原版 ContainerData（存档由原版字段承担）。 */
	public void syncDataFromState() {
		dataAccess.set(DATA_LIT_TIME, furnaceState.getLitTime());
		dataAccess.set(DATA_LIT_DURATION, furnaceState.getLitDuration());
		dataAccess.set(DATA_COOKING_PROGRESS, furnaceState.getCookingProgress());
		dataAccess.set(DATA_COOKING_TOTAL_TIME, furnaceState.getCookingTotalTime());
	}

	/**
	 * 强化熔炉 tick：Baseline {@link AicFurnaceLogic} 的 26.1.2 执行入口。
	 */
	public static void aicServerTick(ServerLevel level, BlockPos pos, BlockState state, AicFurnaceBlockEntity entity) {
		entity.syncStateFromData();
		AicMachineTickContext context = new AicMachineTickContext(
				AicFurnaceLevelAdapter.of(level, entity),
				AicIdentifierMappings.toAic(pos),
				AicFurnaceLevelAdapter.blockStateMapper().toAic(state),
				entity.furnaceState(),
				entity.inputPort(),
				entity.fuelPort(),
				entity.outputPort(),
				(machine, recipe) -> entity.markRecipeUsed(recipe));
		AicFurnaceDefinition.machine().behavior().tick(context);
		entity.syncDataFromState();
	}

	@Override
	public void setBlockState(BlockState state) {
		boolean wasLit = getBlockState().getValue(AbstractFurnaceBlock.LIT);
		boolean isLit = state.getValue(AbstractFurnaceBlock.LIT);
		super.setBlockState(state);
		// LIT 变化 → 通知 Flywheel visual 切换主体纹理模型（furnace ↔ furnace_on）
		if (wasLit != isLit && level != null && level.isClientSide()) {
			VisualizationHelper.queueUpdate(this);
		}
	}

	@Override
	protected Component getDefaultName() {
		return DEFAULT_NAME;
	}

	@Override
	protected AbstractContainerMenu createMenu(int containerId, Inventory inventory) {
		return new FurnaceMenu(containerId, inventory, this, this.dataAccess);
	}

	/**
	 * 熔炉槽位语义的物品能力句柄。
	 *
	 * <p>insert 侧按原版 {@link AbstractFurnaceBlockEntity#canPlaceItem} 校验；
	 * extract 侧按原版 {@code canTakeItemThroughFace} 语义：底面只允许从燃料槽
	 * 取出桶/水桶，其余侧面不限制。</p>
	 */
	private final class FurnaceItemHandler extends ItemStacksResourceHandler {
		private final Direction side;

		private FurnaceItemHandler(Direction side) {
			super(AicFurnaceBlockEntity.this.items);
			this.side = side;
		}

		@Override
		public boolean isValid(int index, ItemResource resource) {
			if (!super.isValid(index, resource) || resource.isEmpty()) {
				return super.isValid(index, resource);
			}
			return AicFurnaceBlockEntity.this.canPlaceItem(index, resource.toStack());
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (side == Direction.DOWN && index == 1
					&& !(resource.is(Items.WATER_BUCKET) || resource.is(Items.BUCKET))) {
				return 0;
			}
			return super.extract(index, resource, amount, transaction);
		}
	}
}
