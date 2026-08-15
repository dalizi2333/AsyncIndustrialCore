// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import org.junit.jupiter.api.Test;

import java.util.Optional;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 反射式 API 的端到端测试：api 层不 import Baseline，但测试环境
 * 类路径完整（api + main + baseline），验证反射桥真实可用。
 */
class AicApiTest {
	@Test
	void apiSurfaceIsPresent() {
		AicApi api = AicApi.instance();
		// 与 Gradle 项目版本保持同步（tasks.test 注入 aic.project.version）
		assertEquals(System.getProperty("aic.project.version"), api.version());
		assertTrue(api.isBaselinePresent());
		assertTrue(api.config().isAvailable());
	}

	@Test
	void registerReadWriteAndListenThroughReflection() {
		AicConfigAccess config = AicApi.instance().config();
		AicConfigValueView view = config.register("api_test", "api_test:counter", AicConfigType.INT, 42);

		assertEquals("api_test:counter", view.id());
		assertEquals(AicConfigType.INT, view.type());
		assertEquals(42, view.defaultValue());
		assertEquals(42, view.get());

		AtomicReference<AicConfigChange> change = new AtomicReference<>();
		view.listen(change::set);
		view.set(7);

		assertEquals(7, view.get());
		assertEquals(7, change.get().newValue());
		assertEquals(42, change.get().oldValue());
	}

	@Test
	void canLookupRegisteredEntryByIds() {
		AicConfigAccess config = AicApi.instance().config();
		config.register("api_test", "api_test:lookup", AicConfigType.STRING, "default");

		assertTrue(config.ids().contains("api_test:lookup"));
		Optional<AicConfigValueView> found = config.get("api_test:lookup");
		assertTrue(found.isPresent());
		assertEquals("default", found.orElseThrow().get());
	}

	@Test
	void wrapperRegistryIsTypedExtensionPoint() {
		AicWrapperRegistry wrappers = AicApi.instance().wrappers();
		Object wrapper = new Object();
		wrappers.register("test:capability", wrapper);

		assertEquals(wrapper, wrappers.get("test:capability").orElseThrow());
		assertTrue(wrappers.ids().contains("test:capability"));
		assertThrows(IllegalStateException.class, () -> wrappers.register("test:capability", new Object()));
	}
}
