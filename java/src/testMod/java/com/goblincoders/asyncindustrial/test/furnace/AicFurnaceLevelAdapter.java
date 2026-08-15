// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.adapter.AicBlockStateMapper2612;
import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.adapter.ServerLevelAdapter2612;
import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicServerLevel;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipe;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeLookup;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.AbstractCookingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

/**
 * 强化熔炉的 {@link AicServerLevel} 26.1.2 装配：
 * 配方查找（smelting → blasting → smoking 回退）、燃料数值与方块状态映射。
 */
public final class AicFurnaceLevelAdapter {
	private static final AicBlockStateMapper2612 MAPPER = new AicBlockStateMapper2612() {
		@Override
		public AicBlockState toAic(BlockState state) {
			return AicBlockState.of(
					AicIdentifierMappings.toAic(state.getValue(AbstractFurnaceBlock.FACING)),
					state.getValue(AbstractFurnaceBlock.LIT));
		}

		@Override
		public BlockState apply(BlockState current, AicBlockState desired) {
			return current.setValue(AbstractFurnaceBlock.FACING, AicIdentifierMappings.toMc(desired.facing()))
					.setValue(AbstractFurnaceBlock.LIT, desired.lit());
		}
	};

	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> SMELTING_CHECK =
			RecipeManager.createCheck(RecipeType.SMELTING);
	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> BLASTING_CHECK =
			RecipeManager.createCheck(RecipeType.BLASTING);
	private static final RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> SMOKING_CHECK =
			RecipeManager.createCheck(RecipeType.SMOKING);

	private AicFurnaceLevelAdapter() {
	}

	public static AicBlockStateMapper2612 blockStateMapper() {
		return MAPPER;
	}

	public static AicServerLevel of(ServerLevel level, AicFurnaceBlockEntity entity) {
		return new ServerLevelAdapter2612(level, MAPPER, lookups(level), fuel -> entity.aicBurnDuration(level, fuel));
	}

	private static Map<AicIdentifier, AicRecipeLookup> lookups(ServerLevel level) {
		return Map.of(
				AicFurnaceDefinition.SMELTING, toLookup(SMELTING_CHECK, AicFurnaceDefinition.SMELTING, level),
				AicFurnaceDefinition.BLASTING, toLookup(BLASTING_CHECK, AicFurnaceDefinition.BLASTING, level),
				AicFurnaceDefinition.SMOKING, toLookup(SMOKING_CHECK, AicFurnaceDefinition.SMOKING, level));
	}

	private static AicRecipeLookup toLookup(RecipeManager.CachedCheck<SingleRecipeInput, ? extends AbstractCookingRecipe> check,
			AicIdentifier recipeType, ServerLevel level) {
		return input -> {
			ItemStack mcInput = AicIdentifierMappings.toMc(input);
			var holder = check.getRecipeFor(new SingleRecipeInput(mcInput), level);
			if (holder.isEmpty()) {
				return null;
			}
			ItemStack result = holder.get().value().assemble(new SingleRecipeInput(mcInput));
			if (result.isEmpty()) {
				return null;
			}
			return new AicRecipe(
					AicIdentifierMappings.toAic(holder.get().id().identifier()),
					recipeType,
					input,
					AicIdentifierMappings.toAic(result),
					holder.get().value().cookingTime());
		};
	}
}
