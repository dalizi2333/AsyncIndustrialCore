// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registration;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.function.Supplier;

/**
 * 创造物品栏注册执行器。
 *
 * <p>图标以不透明 {@code Supplier<?>} 传入（具体物品类型由 Adapter 约定，
 * Baseline 不感知 MC {@code ItemStack}）；返回的注册句柄类型即注册对象类型。</p>
 */
public interface AicCreativeTabRegistrar {
	AicRegistryEntry<?> register(AicIdentifier id, String displayName, Supplier<?> iconSupplier);
}
