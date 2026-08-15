// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

/**
 * 注册执行入口：机器注册 + 各领域注册执行器。
 */
public interface AicRegistrar extends AicMachineRegistrar {
	AicBlockRegistrar blocks();

	AicItemRegistrar items();

	AicCreativeTabRegistrar creativeTabs();

	AicRecipeTypeRegistrar recipeTypes();

	AicRecipeRegistrar recipes();
}
