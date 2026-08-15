// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.configuration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import org.junit.jupiter.api.Test;

import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AicConfigManagerTest {
	@Test
	void registerAndReadWithDefaults() {
		AicConfigManager manager = new AicConfigManager();
		AicConfigValue<Integer> speed = AicConfigValue.of(AicIdentifier.of("general", "speed"), AicConfigValueType.INT, 10)
				.withValidator(value -> value > 0);
		AicConfigEntry<Integer> entry = manager.register(AicConfigCategory.of(AicIdentifier.of("general"), "General"), speed);

		assertEquals(10, entry.get());
		assertEquals(10, entry.defaultValue());
		assertTrue(manager.ids().contains(AicIdentifier.of("general", "speed")));
	}

	@Test
	void setValidatesAndNotifies() {
		AicConfigManager manager = new AicConfigManager();
		AicConfigEntry<Integer> entry = manager.register(AicConfigValue.of(AicIdentifier.of("general", "speed"), AicConfigValueType.INT, 10));
		AtomicInteger events = new AtomicInteger();
		entry.addListener((changed, oldValue, newValue) -> events.incrementAndGet());

		entry.set(20);
		assertEquals(20, entry.get());
		assertEquals(1, events.get());
	}

	@Test
	void invalidValueIsRejected() {
		AicConfigManager manager = new AicConfigManager();
		AicConfigEntry<Integer> entry = manager.register(
				AicConfigValue.of(AicIdentifier.of("general", "speed"), AicConfigValueType.INT, 10)
						.withValidator(value -> value > 0));
		assertThrows(IllegalArgumentException.class, () -> entry.set(-1));
		assertEquals(10, entry.get());
	}

	@Test
	void snapshotIsReadOnlyTree() {
		AicConfigManager manager = new AicConfigManager();
		manager.register(AicConfigValue.of(AicIdentifier.of("general", "speed"), AicConfigValueType.INT, 10));
		AicConfig snapshot = manager.snapshot();
		assertTrue(snapshot.category(AicIdentifier.of("general")).isPresent());
		assertTrue(snapshot.category(AicIdentifier.of("general")).orElseThrow()
				.get(AicIdentifier.of("general", "speed")).isPresent());
	}
}
