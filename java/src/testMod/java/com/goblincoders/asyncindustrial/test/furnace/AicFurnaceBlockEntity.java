// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineTickContext;
import com.goblincoders.asyncindustrial.baseline.machine.AicInputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicOutputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicFuelPort;
import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

/**
 * 强化熔炉方块实体（testMod 示例机器，26.1.2 Adapter 类）。
 *
 * <p>持有 {@link AicFurnaceState}、{@link AicFurnaceLogic} 与一组 1:1 端口；
 * 把 MC {@code NonNullList<ItemStack>}、{@code dataAccess}、{@code RecipeManager}
 * 包装成 Baseline 端口接口。tick 完全委托 Baseline 逻辑。</p>
 *
 * <p>Capability：通过 NeoForge {@code ResourceHandler<ItemResource>} 暴露物品
 * 端口（必要时旧 {@code IItemHandler} 兼容包装，NeoForge 提供
 * {@code IItemHandler.of}）。</p>
 */
public class AicFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
	private static final Component DEFAULT_NAME = Component.translatable("container.furnace");

	private final AicFurnaceState furnaceState = new AicFurnaceState();
	private final AicFurnacePorts ports = new AicFurnacePorts(this);
	// 非 final：原版 loadAdditional 会重建 items 列表，重载后必须重建能力句柄
	private ItemStacksResourceHandler itemHandler;
	private IItemHandler legacyItemHandler;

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
		this.itemHandler = new ItemStacksResourceHandler(this.items);
		this.legacyItemHandler = IItemHandler.of(this.itemHandler);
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

	public ItemStacksResourceHandler itemHandler() {
		return itemHandler;
	}

	public IItemHandler legacyItemHandler() {
		return legacyItemHandler;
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
				entity.outputPort());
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
}
