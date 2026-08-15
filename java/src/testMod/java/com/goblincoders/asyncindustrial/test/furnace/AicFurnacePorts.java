// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.test.furnace;

import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.baseline.AicItemStack;
import com.goblincoders.asyncindustrial.baseline.machine.AicFuelPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicInputPort;
import com.goblincoders.asyncindustrial.baseline.machine.AicOutputPort;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;

import java.util.Objects;

/**
 * 强化熔炉 1:1 端口接线：1 个输入端口、1 个燃料端口、1 个输出端口
 * 接到同一台机器（当前 Java 壳的最小物流形态；.NET 后端将替换端口实现）。
 *
 * <p>槽位下标与 {@code AbstractFurnaceBlockEntity} 一致（0 输入 / 1 燃料 /
 * 2 输出），但不引用其 protected 槽位常量，端口只认自己的槽位语义。</p>
 */
public final class AicFurnacePorts implements AicInputPort, AicFuelPort, AicOutputPort {
	private static final int SLOT_INPUT = 0;
	private static final int SLOT_FUEL = 1;
	private static final int SLOT_RESULT = 2;

	private final AicFurnaceBlockEntity entity;

	public AicFurnacePorts(AicFurnaceBlockEntity entity) {
		this.entity = Objects.requireNonNull(entity, "entity");
	}

	private NonNullList<ItemStack> items() {
		return entity.items();
	}

	private int maxStackSize() {
		return entity.maxStackSize();
	}

	// ===== 输入端口 =====

	@Override
	public AicItemStack peekInput() {
		return AicIdentifierMappings.toAic(items().get(SLOT_INPUT));
	}

	@Override
	public AicItemStack extractInput(int amount) {
		if (amount <= 0) {
			return AicItemStack.EMPTY;
		}
		ItemStack stack = items().get(SLOT_INPUT);
		int actual = Math.min(amount, stack.getCount());
		ItemStack extracted = stack.copy();
		extracted.setCount(actual);
		stack.shrink(actual);
		return AicIdentifierMappings.toAic(extracted);
	}

	// ===== 燃料端口 =====

	@Override
	public AicItemStack peekFuel() {
		return AicIdentifierMappings.toAic(items().get(SLOT_FUEL));
	}

	@Override
	public AicItemStack consumeFuel(int amount) {
		if (amount <= 0) {
			return AicItemStack.EMPTY;
		}
		ItemStack fuel = items().get(SLOT_FUEL);
		int actual = Math.min(amount, fuel.getCount());
		ItemStack consumed = fuel.copy();
		consumed.setCount(actual);
		fuel.shrink(actual);
		if (fuel.isEmpty()) {
			// 26.1.2：getCraftingRemainder 返回 ItemStackTemplate（如桶）
			ItemStackTemplate remainder = consumed.getItem().getCraftingRemainder();
			items().set(SLOT_FUEL, remainder != null ? remainder.create() : ItemStack.EMPTY);
		}
		return AicIdentifierMappings.toAic(consumed);
	}

	@Override
	public boolean tryReplaceFuel(AicItemStack expected, AicItemStack replacement) {
		ItemStack fuel = items().get(SLOT_FUEL);
		if (fuel.is(AicIdentifierMappings.toMc(expected).getItem())) {
			// 与原版语义一致：只消耗 1 个桶，槽位清空时才放回残留物（水桶），
			// 堆叠的 N 个桶不会整体消失
			fuel.shrink(1);
			if (fuel.isEmpty()) {
				items().set(SLOT_FUEL, AicIdentifierMappings.toMc(replacement));
			}
			return true;
		}
		return false;
	}

	// ===== 输出端口 =====

	@Override
	public boolean canAccept(AicItemStack result) {
		ItemStack resultStack = items().get(SLOT_RESULT);
		ItemStack mcResult = AicIdentifierMappings.toMc(result);
		if (resultStack.isEmpty()) {
			return true;
		}
		if (!ItemStack.isSameItemSameComponents(resultStack, mcResult)) {
			return false;
		}
		int resultCount = resultStack.getCount() + mcResult.getCount();
		int maxResultCount = Math.min(maxStackSize(), mcResult.getMaxStackSize());
		return resultCount <= maxResultCount;
	}

	@Override
	public int pushResult(AicItemStack result) {
		ItemStack mcResult = AicIdentifierMappings.toMc(result);
		ItemStack resultStack = items().get(SLOT_RESULT);
		if (resultStack.isEmpty()) {
			items().set(SLOT_RESULT, mcResult.copy());
		} else {
			resultStack.grow(mcResult.getCount());
		}
		return mcResult.getCount();
	}
}
