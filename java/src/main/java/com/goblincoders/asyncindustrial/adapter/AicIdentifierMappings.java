// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.adapter;

import com.goblincoders.asyncindustrial.baseline.AicBlockPos;
import com.goblincoders.asyncindustrial.baseline.AicDirection;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Baseline ↔ 26.1.2 基础类型映射。
 *
 * <p>26.1.2 已使用 {@code Identifier} 命名（旧版本为 {@code ResourceLocation}），
 * 与 AIC 代码一致；漂移 26.3 时本类几乎不变。</p>
 */
public final class AicIdentifierMappings {
	private AicIdentifierMappings() {
	}

	public static Identifier toMc(AicIdentifier id) {
		return Identifier.fromNamespaceAndPath(id.namespace(), id.path());
	}

	public static AicIdentifier toAic(Identifier id) {
		return AicIdentifier.of(id.getNamespace(), id.getPath());
	}

	public static Direction toMc(AicDirection direction) {
		return switch (direction) {
			case DOWN -> Direction.DOWN;
			case UP -> Direction.UP;
			case NORTH -> Direction.NORTH;
			case SOUTH -> Direction.SOUTH;
			case WEST -> Direction.WEST;
			case EAST -> Direction.EAST;
		};
	}

	public static AicDirection toAic(Direction direction) {
		return switch (direction) {
			case DOWN -> AicDirection.DOWN;
			case UP -> AicDirection.UP;
			case NORTH -> AicDirection.NORTH;
			case SOUTH -> AicDirection.SOUTH;
			case WEST -> AicDirection.WEST;
			case EAST -> AicDirection.EAST;
		};
	}

	public static BlockPos toMc(AicBlockPos pos) {
		return new BlockPos(pos.x(), pos.y(), pos.z());
	}

	public static AicBlockPos toAic(BlockPos pos) {
		return AicBlockPos.of(pos.getX(), pos.getY(), pos.getZ());
	}

	/**
	 * ItemStack → AicItemStack（只保留注册 id 与数量，组件级信息不在
	 * Baseline 最小物品栈抽象范围内）。
	 */
	public static AicItemStack toAic(ItemStack stack) {
		if (stack.isEmpty()) {
			return AicItemStack.EMPTY;
		}
		Identifier id = BuiltInRegistries.ITEM.getKey(stack.getItem());
		if (id == null) {
			return AicItemStack.EMPTY;
		}
		return AicItemStack.of(toAic(id), stack.getCount());
	}

	public static ItemStack toMc(AicItemStack stack) {
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		Item item = BuiltInRegistries.ITEM.getValue(toMc(stack.item()));
		if (item == null) {
			return ItemStack.EMPTY;
		}
		return new ItemStack(item, stack.count());
	}
}
