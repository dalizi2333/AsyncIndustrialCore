// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.registry;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * AIC 物品注册表。
 */
public final class AicItems {
	public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(AsyncIndustrialCore.MOD_ID);

	/** registerSimpleBlockItem 自动 setId 并复用方块描述前缀（26.1.2 Item 构造器要求 id 预设）。 */
	public static final DeferredItem<BlockItem> FURNACE =
			ITEMS.registerSimpleBlockItem("furnace", AicBlocks.FURNACE);

	private AicItems() {
	}
}
