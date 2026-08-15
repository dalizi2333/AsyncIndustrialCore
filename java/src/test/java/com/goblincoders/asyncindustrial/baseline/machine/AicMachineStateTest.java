// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AicMachineStateTest {
	@Test
	void advancesProgressWithSpeedMultiplier() {
		AicMachineState state = new AicMachineState();
		state.setTotalProgress(20);
		state.setSpeedMultiplier(2.0F);
		assertFalse(state.advance(5));
		assertEquals(10, state.getProgress());
		assertTrue(state.advance(10));
		assertEquals(20, state.getProgress());
		assertEquals(1.0F, state.progressRatio());
	}

	@Test
	void resetClearsWork() {
		AicMachineState state = new AicMachineState();
		state.setCanWork(true);
		state.setTotalProgress(10);
		state.setProgress(8);
		state.setActiveRecipe(AicIdentifier.of("minecraft", "smelting"));
		state.reset();
		assertFalse(state.canWork());
		assertEquals(0, state.getProgress());
		assertEquals(0, state.getTotalProgress());
	}
}
