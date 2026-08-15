// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.function.Supplier;

/**
 * 配方注册执行器。
 */
public interface AicRecipeRegistrar {
	/** 向给定配方类型注册一条配方。 */
	AicRegistryEntry<?> register(AicIdentifier id, AicIdentifier recipeTypeId, Supplier<?> factory);
}
