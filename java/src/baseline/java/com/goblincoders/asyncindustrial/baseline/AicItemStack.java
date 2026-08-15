// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline;

import java.util.Objects;

/**
 * 最小物品栈抽象：空、count、copy、shrink、sameItem。
 *
 * <p>物品内容以 {@link AicIdentifier} 表示（丢失 NBT 等细粒度组件信息），
 * 只覆盖 Baseline 核心机器逻辑所需的语义；组件级等价判断由适配层补充。</p>
 */
public final class AicItemStack {
	/** 空物品栈单例。 */
	public static final AicItemStack EMPTY = new AicItemStack(null, 0);

	private final AicIdentifier item;
	private final int count;

	private AicItemStack(AicIdentifier item, int count) {
		if (count < 0) {
			throw new IllegalArgumentException("count 不能为负: " + count);
		}
		if ((item == null) != (count == 0)) {
			throw new IllegalArgumentException("item 与 count 不一致: " + item + " x" + count);
		}
		this.item = item;
		this.count = count;
	}

	public static AicItemStack empty() {
		return EMPTY;
	}

	public static AicItemStack of(AicIdentifier item) {
		return of(item, 1);
	}

	public static AicItemStack of(AicIdentifier item, int count) {
		Objects.requireNonNull(item, "item");
		return count <= 0 ? EMPTY : new AicItemStack(item, count);
	}

	public boolean isEmpty() {
		return count == 0;
	}

	/** 物品标识；空栈返回 {@code null}。 */
	public AicIdentifier item() {
		return item;
	}

	public int count() {
		return count;
	}

	/** 空栈对任何物品返回 {@code false}。 */
	public boolean is(AicIdentifier other) {
		return !isEmpty() && item.equals(other);
	}

	/** 只比较物品标识（忽略数量）；两个空栈视为相同。 */
	public boolean sameItem(AicItemStack other) {
		Objects.requireNonNull(other, "other");
		if (isEmpty() || other.isEmpty()) {
			return isEmpty() && other.isEmpty();
		}
		return item.equals(other.item);
	}

	/** 比较物品标识与数量。 */
	public boolean sameItemFull(AicItemStack other) {
		return sameItem(other) && count == other.count;
	}

	public AicItemStack copy() {
		return this;
	}

	public AicItemStack copyWithCount(int newCount) {
		if (newCount <= 0) {
			return EMPTY;
		}
		if (isEmpty()) {
			throw new IllegalStateException("空栈不能设置数量");
		}
		return new AicItemStack(item, newCount);
	}

	/** 返回数量减少 {@code amount} 后的新栈（不可变语义）。 */
	public AicItemStack shrink(int amount) {
		if (amount < 0) {
			throw new IllegalArgumentException("amount 不能为负: " + amount);
		}
		if (amount >= count) {
			return EMPTY;
		}
		return new AicItemStack(item, count - amount);
	}

	/** 返回数量增加 {@code amount} 后的新栈（不可变语义）。 */
	public AicItemStack grow(int amount) {
		if (amount < 0) {
			throw new IllegalArgumentException("amount 不能为负: " + amount);
		}
		if (isEmpty()) {
			throw new IllegalStateException("空栈不能增加数量");
		}
		return new AicItemStack(item, count + amount);
	}

	@Override
	public boolean equals(Object other) {
		if (this == other) {
			return true;
		}
		if (!(other instanceof AicItemStack that)) {
			return false;
		}
		return count == that.count && Objects.equals(item, that.item);
	}

	@Override
	public int hashCode() {
		return Objects.hash(item, count);
	}

	@Override
	public String toString() {
		return isEmpty() ? "AicItemStack[EMPTY]" : "AicItemStack[" + item + " x" + count + "]";
	}
}
