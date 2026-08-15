// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AicResourceHandlerTest {
	@Test
	void resourceTypesAreRegisteredNotHardcoded() {
		assertEquals(AicResourceType.ITEM, AicResourceType.find(AicIdentifier.of("item")).orElseThrow());
		assertTrue(AicResourceType.values().contains(AicResourceType.FLUID));
	}

	@Test
	void itemResourceRoundTrips() {
		AicResource resource = AicResource.item(AicItemStack.of(AicIdentifier.of("minecraft", "iron_ingot"), 4));
		assertEquals(AicResourceType.ITEM, resource.type());
		assertEquals(4, resource.contentAs(AicItemStack.class).count());
	}

	@Test
	void emptyHandlerRejectsEverything() {
		AicResourceHandler handler = AicResourceHandlers.empty();
		assertEquals(0, handler.size());
		AicResource item = AicResource.item(AicItemStack.of(AicIdentifier.of("minecraft", "stone")));
		assertEquals(1L, handler.insert(0, item, 1, AicTransaction.SIMULATE));
	}
}
