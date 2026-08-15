// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

/**
 * 资源种类注册表（不是硬编码枚举）。
 *
 * <p>内置 {@code ITEM} / {@code FLUID} / {@code ENERGY} / {@code CHEMICAL}，
 * 其他 mod 可注册 {@code EU} / {@code MANA} / {@code HEAT} 等新类型。</p>
 */
public final class AicResourceType implements Comparable<AicResourceType> {
	private static final ConcurrentMap<AicIdentifier, AicResourceType> REGISTRY = new ConcurrentHashMap<>();

	/** 物品资源类型（NeoForge {@code ResourceHandler<ItemResource>}）。 */
	public static final AicResourceType ITEM = register(AicIdentifier.of("item"));
	/** 流体资源类型（NeoForge {@code ResourceHandler<FluidResource>}）。 */
	public static final AicResourceType FLUID = register(AicIdentifier.of("fluid"));
	/** 能量资源类型（NeoForge {@code EnergyHandler}；FE/EU/魔力/热量均为不同能量资源）。 */
	public static final AicResourceType ENERGY = register(AicIdentifier.of("energy"));
	/** 化学品资源类型（Mekanism {@code IChemicalHandler} 等）。 */
	public static final AicResourceType CHEMICAL = register(AicIdentifier.of("chemical"));

	private final AicIdentifier id;

	private AicResourceType(AicIdentifier id) {
		this.id = Objects.requireNonNull(id, "id");
	}

	/** 注册新资源类型；id 已存在时返回既有实例。 */
	public static AicResourceType register(AicIdentifier id) {
		Objects.requireNonNull(id, "id");
		AicResourceType existing = REGISTRY.putIfAbsent(id, new AicResourceType(id));
		return existing != null ? existing : REGISTRY.get(id);
	}

	public static Optional<AicResourceType> find(AicIdentifier id) {
		return Optional.ofNullable(REGISTRY.get(id));
	}

	/** 当前已注册的全部资源类型快照。 */
	public static Collection<AicResourceType> values() {
		return Map.copyOf(REGISTRY).values();
	}

	public AicIdentifier id() {
		return id;
	}

	@Override
	public int compareTo(AicResourceType other) {
		return id.toString().compareTo(other.id().toString());
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof AicResourceType that && id.equals(that.id);
	}

	@Override
	public int hashCode() {
		return id.hashCode();
	}

	@Override
	public String toString() {
		return "AicResourceType[" + id + "]";
	}
}
