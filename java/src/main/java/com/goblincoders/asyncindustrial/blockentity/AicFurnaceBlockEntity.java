// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.blockentity;

import com.goblincoders.asyncindustrial.registry.AicBlockEntityTypes;
import dev.engine_room.flywheel.lib.visualization.VisualizationHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.FurnaceMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.core.NonNullList;
import net.minecraft.world.inventory.ContainerData;
import org.jspecify.annotations.Nullable;

/**
 * 强化熔炉方块实体。
 *
 * <p>调试阶段复用原版 {@link AbstractFurnaceBlockEntity} 容器/存档/原版熔炉 GUI
 * （{@link FurnaceMenu}），但 tick 为自实现的 {@link #aicServerTick}：
 * 配方兼容 smelting → blasting → smoking 三级回退（26.1.2 起矿石烧炼已迁至
 * blasting，原版熔炉烧不了矿石，强化熔炉作为加强版需兼容）。</p>
 *
 * <p>tick 状态经 protected {@code dataAccess} 读写（原版 tick 字段为 private，
 * 索引即 {@code DATA_*} 常量）。</p>
 */
public class AicFurnaceBlockEntity extends AbstractFurnaceBlockEntity {
	private static final Component DEFAULT_NAME = Component.translatable("container.furnace");

	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> SMELTING_CHECK =
			RecipeManager.createCheck(RecipeType.SMELTING);
	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> BLASTING_CHECK =
			RecipeManager.createCheck(RecipeType.BLASTING);
	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> SMOKING_CHECK =
			RecipeManager.createCheck(RecipeType.SMOKING);

	public AicFurnaceBlockEntity(BlockPos pos, BlockState state) {
		super(AicBlockEntityTypes.FURNACE.get(), pos, state, RecipeType.SMELTING);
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

	/** smelting → blasting → smoking 顺序回退，先命中先用。 */
	private static @Nullable RecipeHolder<? extends AbstractCookingRecipe> findRecipe(SingleRecipeInput input, ServerLevel level) {
		var smelting = SMELTING_CHECK.getRecipeFor(input, level);
		if (smelting.isPresent()) {
			return smelting.get();
		}
		var blasting = BLASTING_CHECK.getRecipeFor(input, level);
		if (blasting.isPresent()) {
			return blasting.get();
		}
		return SMOKING_CHECK.getRecipeFor(input, level).orElse(null);
	}

	/**
	 * 强化熔炉 tick：结构与原版 serverTick 对齐，差异点为多配方回退
	 * 与每轮开始时按命中配方刷新总时长。
	 */
	public static void aicServerTick(ServerLevel level, BlockPos pos, BlockState state, AicFurnaceBlockEntity entity) {
		ContainerData data = entity.dataAccess;
		boolean changed = false;
		boolean isLit;
		boolean wasLit;
		if (data.get(DATA_LIT_TIME) > 0) {
			wasLit = true;
			data.set(DATA_LIT_TIME, data.get(DATA_LIT_TIME) - 1);
			isLit = data.get(DATA_LIT_TIME) > 0;
		} else {
			wasLit = false;
			isLit = false;
		}

		ItemStack fuel = entity.items.get(SLOT_FUEL);
		ItemStack ingredient = entity.items.get(SLOT_INPUT);
		boolean hasIngredient = !ingredient.isEmpty();
		boolean hasFuel = !fuel.isEmpty();
		if (isLit || hasFuel && hasIngredient) {
			if (hasIngredient) {
				SingleRecipeInput input = new SingleRecipeInput(ingredient);
				RecipeHolder<? extends AbstractCookingRecipe> recipe = findRecipe(input, level);
				if (recipe != null) {
					int maxStackSize = entity.getMaxStackSize();
					ItemStack burnResult = recipe.value().assemble(input);
					if (!burnResult.isEmpty() && canBurn(entity.items, maxStackSize, burnResult)) {
						if (!isLit) {
							int newLitTime = entity.getBurnDuration(level.fuelValues(), fuel);
							data.set(DATA_LIT_TIME, newLitTime);
							data.set(DATA_LIT_DURATION, newLitTime);
							if (newLitTime > 0) {
								consumeFuel(entity.items, fuel);
								isLit = true;
								changed = true;
							}
						}

						if (isLit) {
							int timer = data.get(DATA_COOKING_PROGRESS);
							if (timer == 0) {
								data.set(DATA_COOKING_TOTAL_TIME, recipe.value().cookingTime());
							}
							timer++;
							if (timer == data.get(DATA_COOKING_TOTAL_TIME)) {
								timer = 0;
								data.set(DATA_COOKING_TOTAL_TIME, recipe.value().cookingTime());
								burn(entity.items, ingredient, burnResult);
								entity.setRecipeUsed(recipe);
								changed = true;
							}
							data.set(DATA_COOKING_PROGRESS, timer);
						} else {
							data.set(DATA_COOKING_PROGRESS, 0);
						}
					} else {
						data.set(DATA_COOKING_PROGRESS, 0);
					}
				}
			} else {
				data.set(DATA_COOKING_PROGRESS, 0);
			}
		} else if (data.get(DATA_COOKING_PROGRESS) > 0) {
			data.set(DATA_COOKING_PROGRESS, Mth.clamp(data.get(DATA_COOKING_PROGRESS) - 2, 0, data.get(DATA_COOKING_TOTAL_TIME)));
		}

		if (wasLit != isLit) {
			changed = true;
			state = state.setValue(AbstractFurnaceBlock.LIT, isLit);
			level.setBlock(pos, state, 3);
		}

		if (changed) {
			setChanged(level, pos, state);
		}
	}

	private static void consumeFuel(NonNullList<ItemStack> items, ItemStack fuel) {
		var fuelItem = fuel.getItem();
		fuel.shrink(1);
		if (fuel.isEmpty()) {
			var remainder = fuelItem.getCraftingRemainder();
			items.set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
		}
	}

	private static boolean canBurn(NonNullList<ItemStack> items, int maxStackSize, ItemStack burnResult) {
		ItemStack resultStack = items.get(SLOT_RESULT);
		if (resultStack.isEmpty()) {
			return true;
		} else if (!ItemStack.isSameItemSameComponents(resultStack, burnResult)) {
			return false;
		} else {
			int resultCount = resultStack.getCount() + burnResult.count();
			int maxResultCount = Math.min(maxStackSize, burnResult.getMaxStackSize());
			return resultCount <= maxResultCount;
		}
	}

	private static void burn(NonNullList<ItemStack> items, ItemStack ingredient, ItemStack result) {
		ItemStack resultStack = items.get(SLOT_RESULT);
		if (resultStack.isEmpty()) {
			items.set(SLOT_RESULT, result.copy());
		} else {
			resultStack.grow(result.getCount());
		}

		if (ingredient.is(Items.WET_SPONGE) && !items.get(SLOT_FUEL).isEmpty() && items.get(SLOT_FUEL).is(Items.BUCKET)) {
			items.get(SLOT_FUEL).shrink(1);
			if (items.get(SLOT_FUEL).isEmpty()) {
				items.set(SLOT_FUEL, new ItemStack(Items.WATER_BUCKET, 1));
			}
		}

		ingredient.shrink(1);
	}
}
