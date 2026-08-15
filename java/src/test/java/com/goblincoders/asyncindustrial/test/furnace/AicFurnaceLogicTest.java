// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.baseline.AicBlockPos;
import com.goblincoders.asyncindustrial.baseline.AicBlockState;
import com.goblincoders.asyncindustrial.baseline.AicDirection;
import com.goblincoders.asyncindustrial.baseline.AicFuelProvider;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.AicServerLevel;
import com.goblincoders.asyncindustrial.baseline.machine.AicFuelPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicInputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineTickContext;
import com.goblincoders.asyncindustrial.baseline.machine.AicOutputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipe;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeCompletionListener;
import com.goblincoders.asyncindustrial.baseline.machine.AicRecipeLookup;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 强化熔炉核心烧炼逻辑的无 MC 单元测试：
 * 1:1 端口 + {@link AicMachineState} 等价行为验证。
 */
class AicFurnaceLogicTest {
	private static final AicIdentifier RAW_IRON = AicIdentifier.of("minecraft", "raw_iron");
	private static final AicIdentifier IRON_INGOT = AicIdentifier.of("minecraft", "iron_ingot");
	private static final AicIdentifier COAL = AicIdentifier.of("minecraft", "coal");

	private TestLevel level;
	private TestPorts ports;
	private AicFurnaceState furnace;

	private void setup(AicRecipe recipe) {
		Map<AicIdentifier, AicRecipeLookup> lookups = new HashMap<>();
		lookups.put(AicFurnaceDefinition.SMELTING, input -> recipe.type().equals(AicFurnaceDefinition.SMELTING) ? recipe : null);
		lookups.put(AicFurnaceDefinition.BLASTING, input -> recipe.type().equals(AicFurnaceDefinition.BLASTING) ? recipe : null);
		lookups.put(AicFurnaceDefinition.SMOKING, input -> recipe.type().equals(AicFurnaceDefinition.SMOKING) ? recipe : null);
		level = new TestLevel(lookups, fuel -> fuel.is(COAL) ? 1600 : 0);
		ports = new TestPorts(AicItemStack.of(RAW_IRON), AicItemStack.of(COAL));
		furnace = new AicFurnaceState();
	}

	private void tick() {
		AicFurnaceLogic.INSTANCE.tick(new AicMachineTickContext(
				level,
				AicBlockPos.of(0, 0, 0),
				level.getBlockState(AicBlockPos.of(0, 0, 0)),
				furnace,
				ports,
				ports,
				ports,
				AicRecipeCompletionListener.NOOP));
	}

	@Test
	void smeltsWithSmeltingRecipeFirst() {
		AicRecipe recipe = new AicRecipe(
				AicIdentifier.of("test", "raw_iron_smelting"),
				AicFurnaceDefinition.SMELTING,
				AicItemStack.of(RAW_IRON),
				AicItemStack.of(IRON_INGOT),
				200);
		setup(recipe);

		for (int i = 0; i < 200; i++) {
			tick();
		}

		assertTrue(ports.input.isEmpty());
		assertTrue(ports.fuel.isEmpty());
		assertEquals(1, ports.output.count());
		assertTrue(ports.output.is(IRON_INGOT));
		assertEquals(recipe.id(), furnace.getActiveRecipe());
		assertTrue(level.blockState.lit());
		assertEquals(0, furnace.getCookingProgress());
	}

	@Test
	void fallsBackToBlastingWhenSmeltingMisses() {
		AicRecipe recipe = new AicRecipe(
				AicIdentifier.of("test", "raw_iron_blasting"),
				AicFurnaceDefinition.BLASTING,
				AicItemStack.of(RAW_IRON),
				AicItemStack.of(IRON_INGOT),
				100);
		setup(recipe);

		for (int i = 0; i < 100; i++) {
			tick();
		}

		assertEquals(1, ports.output.count());
		assertEquals(recipe.id(), furnace.getActiveRecipe());
		assertTrue(level.changedEvents > 0);
	}

	@Test
	void doesNotCookWithoutFuel() {
		AicRecipe recipe = new AicRecipe(
				AicIdentifier.of("test", "raw_iron_smelting"),
				AicFurnaceDefinition.SMELTING,
				AicItemStack.of(RAW_IRON),
				AicItemStack.of(IRON_INGOT),
				200);
		setup(recipe);
		ports.fuel = AicItemStack.EMPTY;

		for (int i = 0; i < 200; i++) {
			tick();
		}

		assertFalse(furnace.isLit());
		assertTrue(ports.output.isEmpty());
		assertTrue(ports.input.is(RAW_IRON));
	}

	private static final class TestLevel implements AicServerLevel {
		private final Map<AicIdentifier, AicRecipeLookup> lookups;
		private final AicFuelProvider fuelProvider;
		private AicBlockState blockState = AicBlockState.of(AicDirection.NORTH, false);
		private int changedEvents;

		private TestLevel(Map<AicIdentifier, AicRecipeLookup> lookups, AicFuelProvider fuelProvider) {
			this.lookups = lookups;
			this.fuelProvider = fuelProvider;
		}

		@Override
		public boolean isClientSide() {
			return false;
		}

		@Override
		public AicBlockState getBlockState(AicBlockPos pos) {
			return blockState;
		}

		@Override
		public void setBlock(AicBlockPos pos, AicBlockState state) {
			this.blockState = state;
		}

		@Override
		public void setBlockAndUpdate(AicBlockPos pos, AicBlockState state) {
			this.blockState = state;
		}

		@Override
		public void setChanged(AicBlockPos pos, AicBlockState state) {
			changedEvents++;
		}

		@Override
		public AicRecipeLookup recipeLookup(AicIdentifier recipeType) {
			return lookups.getOrDefault(recipeType, input -> null);
		}

		@Override
		public AicFuelProvider fuelValues() {
			return fuelProvider;
		}
	}

	private static final class TestPorts implements AicInputPort, AicFuelPort, AicOutputPort {
		private AicItemStack input;
		private AicItemStack fuel;
		private AicItemStack output = AicItemStack.EMPTY;

		private TestPorts(AicItemStack input, AicItemStack fuel) {
			this.input = input;
			this.fuel = fuel;
		}

		@Override
		public AicItemStack peekInput() {
			return input;
		}

		@Override
		public AicItemStack extractInput(int amount) {
			int actual = Math.min(amount, input.count());
			AicItemStack extracted = input.copyWithCount(actual);
			input = input.shrink(actual);
			return extracted;
		}

		@Override
		public AicItemStack peekFuel() {
			return fuel;
		}

		@Override
		public AicItemStack consumeFuel(int amount) {
			int actual = Math.min(amount, fuel.count());
			AicItemStack consumed = fuel.copyWithCount(actual);
			fuel = fuel.shrink(actual);
			return consumed;
		}

		@Override
		public boolean canAccept(AicItemStack result) {
			if (output.isEmpty()) {
				return true;
			}
			return output.sameItem(result) && output.count() + result.count() <= 64;
		}

		@Override
		public int pushResult(AicItemStack result) {
			output = output.isEmpty() ? result.copyWithCount(result.count()) : output.grow(result.count());
			return result.count();
		}
	}
}
