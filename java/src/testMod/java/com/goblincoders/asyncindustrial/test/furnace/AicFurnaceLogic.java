// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineBehavior;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineTickContext;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipe;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeMatcher;

import java.util.Optional;

/**
 * 强化熔炉逻辑：基于 {@code AicMachineState} + 1:1 端口的实现
 * （不是最终 .NET 架构，用于验证框架能支撑真实机器）。
 *
 * <p>算法与迁移前 {@code aicServerTick} 对齐：</p>
 * <ol>
 *   <li>输入端口尝试配方匹配（smelting → blasting → smoking 回退）</li>
 *   <li>匹配成功后把工作推送给 {@link AicFurnaceState}</li>
 *   <li>推进机器状态（燃料、进度、LIT）</li>
 *   <li>输出端口拉取成果并写回输出槽</li>
 * </ol>
 *
 * <p>本类不 import Minecraft/NeoForge，可在无 MC 环境下做单元测试。</p>
 */
public final class AicFurnaceLogic implements AicMachineBehavior {
	public static final AicFurnaceLogic INSTANCE = new AicFurnaceLogic();

	private static final AicIdentifier WET_SPONGE = AicIdentifier.of("minecraft", "wet_sponge");
	private static final AicIdentifier BUCKET = AicIdentifier.of("minecraft", "bucket");
	private static final AicIdentifier WATER_BUCKET = AicIdentifier.of("minecraft", "water_bucket");

	private AicFurnaceLogic() {
	}

	@Override
	public void tick(AicMachineTickContext context) {
		if (!(context.machine() instanceof AicFurnaceState furnace)) {
			throw new IllegalArgumentException("强化熔炉逻辑需要 AicFurnaceState，实际: " + context.machine());
		}
		AicMachineDefinition definition = AicFurnaceDefinition.machine();

		boolean changed = false;
		boolean isLit;
		boolean wasLit = furnace.isLit();
		if (furnace.getLitTime() > 0) {
			furnace.setLitTime(furnace.getLitTime() - 1);
			isLit = furnace.isLit();
		} else {
			isLit = false;
		}

		AicItemStack fuel = context.fuel().peekFuel();
		AicItemStack ingredient = context.input().peekInput();
		boolean hasIngredient = !ingredient.isEmpty();
		boolean hasFuel = !fuel.isEmpty();
		if (isLit || (hasFuel && hasIngredient)) {
			if (hasIngredient) {
				Optional<AicRecipe> match = AicRecipeMatcher.tryMatchRecipe(context.level(), definition.recipeTypes(), ingredient);
				if (match.isPresent()) {
					AicRecipe recipe = match.get();
					if (context.output().canAccept(recipe.result())) {
						if (!isLit) {
							int newLitTime = context.fuel().getBurnDuration(context.level().fuelValues());
							furnace.setLitTime(newLitTime);
							furnace.setLitDuration(newLitTime);
							if (newLitTime > 0) {
								context.fuel().consumeFuel(1);
								isLit = true;
								changed = true;
							}
						}

						if (isLit) {
							int timer = furnace.getCookingProgress();
							if (timer == 0) {
								furnace.setCookingTotalTime(recipe.processingTime());
							}
							timer++;
							if (timer >= furnace.getCookingTotalTime()) {
								timer = 0;
								furnace.setCookingTotalTime(recipe.processingTime());
								context.output().pushResult(recipe.result());
								context.input().extractInput(1);
								if (ingredient.is(WET_SPONGE) && context.fuel().peekFuel().is(BUCKET)) {
									context.fuel().tryReplaceFuel(AicItemStack.of(BUCKET), AicItemStack.of(WATER_BUCKET));
								}
								furnace.setActiveRecipe(recipe.id());
								context.onRecipeCompleted().onRecipeCompleted(furnace, recipe);
								changed = true;
							}
							furnace.setCookingProgress(timer);
						} else {
							furnace.setCookingProgress(0);
						}
					} else {
						furnace.setCookingProgress(0);
					}
				}
			} else {
				furnace.setCookingProgress(0);
			}
		} else if (furnace.getCookingProgress() > 0) {
			// 与原版一致：熄灭/无工作输入时进度每 tick 回退 2，夹在 [0, total]
			int regressed = Math.max(0, furnace.getCookingProgress() - 2);
			furnace.setCookingProgress(Math.min(regressed, furnace.getCookingTotalTime()));
		}

		furnace.mirrorMachineProgress();

		AicBlockState newState = context.state();
		if (wasLit != isLit) {
			changed = true;
			newState = newState.withLit(isLit);
			context.level().setBlockAndUpdate(context.pos(), newState);
		}

		if (changed) {
			context.level().setChanged(context.pos(), newState);
		}
	}
}
