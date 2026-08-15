// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.adapter.AicMachineAdapter;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistryEntry;
import com.goblincoders.asyncindustrial.registry.AicRegistrate2612;
import com.tterrag.registrate.util.entry.BlockEntry;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.AbstractFurnaceBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.capabilities.Capabilities;

/**
 * 强化熔炉的 26.1.2 注册适配器：消费 {@link AicFurnaceDefinition}，
 * 用 {@link AicRegistrate2612} 注册方块/物品/创造物品栏/方块实体与 Capability。
 */
public final class AicFurnaceMachineAdapter implements AicMachineAdapter {
	public static final AicFurnaceMachineAdapter INSTANCE = new AicFurnaceMachineAdapter();

	private static BlockEntry<AicFurnaceBlock> FURNACE_BLOCK;
	private static ItemEntry<BlockItem> FURNACE_ITEM;
	private static BlockEntityEntry<AicFurnaceBlockEntity> FURNACE_ENTITY;

	private AicFurnaceMachineAdapter() {
	}

	public static BlockEntityType<AicFurnaceBlockEntity> furnaceEntityType() {
		return FURNACE_ENTITY.get();
	}

	@Override
	public AicIdentifier machineId() {
		return AicFurnaceDefinition.ID;
	}

	@Override
	public AicRegistryEntry<?> register(AicRegistrar registrar, AicMachineDefinition definition) {
		AicRegistrate2612 registrate = (AicRegistrate2612) registrar;
		String name = definition.id().path();

		// 创造物品栏（走 Baseline AicCreativeTabRegistrar；图标在 tab 构建事件时取值。
		// Registrate 的 defaultCreativeTab(String, Consumer) 会同时把该 tab 设为
		// “默认物品栏”，simpleItem() 自动把物品加进去——不能再手动 accept 一次）
		if (definition.creativeTab() != null) {
			AicIdentifier tabId = definition.creativeTab().id();
			registrar.creativeTabs().register(
					tabId,
					definition.creativeTab().displayName(),
					() -> new ItemStack(FURNACE_ITEM.get()));
		}

		// 方块 + 方块物品（simpleItem 链会先注册物品再注册方块）
		FURNACE_BLOCK = registrate.block(name, AicFurnaceBlock::new)
				.properties(properties -> BlockBehaviour.Properties.of()
						.mapColor(MapColor.STONE)
						.sound(SoundType.STONE)
						.requiresCorrectToolForDrops()
						.strength(3.5F)
						.lightLevel(state -> state.getValue(AbstractFurnaceBlock.LIT) ? definition.block().litLightLevel() : 0))
				.simpleItem()
				.register();
		FURNACE_ITEM = ItemEntry.cast(registrate.get(name, Registries.ITEM));

		// 方块实体 + NeoForge Capability（ResourceHandler<ItemResource>，兼容旧 IItemHandler）
		FURNACE_ENTITY = registrate.blockEntity(name, AicFurnaceBlockEntity::new)
				.validBlock(FURNACE_BLOCK)
				.registerCapability(event -> event.registerBlockEntity(
						Capabilities.Item.BLOCK,
						FURNACE_ENTITY.get(),
						(blockEntity, side) -> blockEntity.itemHandler()))
				.register();

		// 机器注册结果句柄（后续引用以方块/物品条目为准）
		return new AicRegistryEntry<>() {
			@Override
			public AicIdentifier id() {
				return definition.id();
			}

			@Override
			public AicMachineDefinition get() {
				return definition;
			}
		};
	}
}
