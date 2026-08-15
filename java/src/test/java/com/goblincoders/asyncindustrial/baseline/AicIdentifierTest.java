// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AicIdentifierTest {
	@Test
	void parsesNamespacePath() {
		AicIdentifier id = AicIdentifier.parse("minecraft:iron_ingot");
		assertEquals("minecraft", id.namespace());
		assertEquals("iron_ingot", id.path());
		assertEquals("minecraft:iron_ingot", id.toString());
	}

	@Test
	void defaultsToAicNamespace() {
		AicIdentifier id = AicIdentifier.parse("furnace");
		assertEquals(AicIdentifier.DEFAULT_NAMESPACE, id.namespace());
	}

	@Test
	void rejectsInvalidNamespace() {
		assertThrows(IllegalArgumentException.class, () -> AicIdentifier.of("Bad Namespace", "x"));
	}

	@Test
	void equalityIsByNamespaceAndPath() {
		assertEquals(AicIdentifier.of("a:b".split(":")[0], "b"), AicIdentifier.parse("a:b"));
		assertTrue(AicIdentifier.of("a", "b").equals(AicIdentifier.parse("a:b")));
	}
}
