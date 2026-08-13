// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.registry;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import com.goblincoders.asyncindustrial.blockentity.AicFurnaceBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * AIC 方块实体类型注册表。
 */
public final class AicBlockEntityTypes {
	public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES =
			DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, AsyncIndustrialCore.MOD_ID);

	public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AicFurnaceBlockEntity>> FURNACE =
			BLOCK_ENTITY_TYPES.register("furnace",
					() -> new BlockEntityType<>(AicFurnaceBlockEntity::new, AicBlocks.FURNACE.get()));

	private AicBlockEntityTypes() {
	}
}
