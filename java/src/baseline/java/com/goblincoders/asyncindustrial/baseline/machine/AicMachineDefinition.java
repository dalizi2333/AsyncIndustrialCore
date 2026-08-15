// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.machine;

import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.resource.AicResourceType;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * ★ 机器定义 IR（一等公民）。
 *
 * <p>AIC 的机器不由 Java 类直接“声明”，而由本定义统一描述。TS 未来是机器
 * 定义的一等公民入口；实现 TS Bridge 之前，Java 直接构造本实例，消费端不变。</p>
 *
 * <p>定义包含：身份、默认名、方块/物品/创造物品栏元数据、端口、配方类型、
 * 行为、渲染、未来音效占位。注册由 {@code AicRegistrar} 消费本定义执行。</p>
 */
public final class AicMachineDefinition {
	/** 端口角色。 */
	public enum PortRole {
		INPUT,
		OUTPUT,
		FUEL,
		ENERGY,
		CHEMICAL,
		CUSTOM,
	}

	/** 端口声明：角色 + 接受的资源类型（不绑定具体资源种类）。 */
	public record AicPortSpec(PortRole role, List<AicResourceType> resourceTypes) {
		public AicPortSpec {
			Objects.requireNonNull(role, "role");
			resourceTypes = List.copyOf(Objects.requireNonNull(resourceTypes, "resourceTypes"));
		}

		public static AicPortSpec of(PortRole role, AicResourceType... resourceTypes) {
			return new AicPortSpec(role, List.of(resourceTypes));
		}
	}

	/** 方块注册元数据。 */
	public record AicBlockSpec(AicIdentifier id, boolean litSensitive, int litLightLevel) {
		public AicBlockSpec {
			Objects.requireNonNull(id, "id");
			if (litLightLevel < 0 || litLightLevel > 15) {
				throw new IllegalArgumentException("litLightLevel 必须在 0..15: " + litLightLevel);
			}
		}

		public static AicBlockSpec of(AicIdentifier id) {
			return new AicBlockSpec(id, false, 0);
		}

		public static AicBlockSpec lit(AicIdentifier id, int litLightLevel) {
			return new AicBlockSpec(id, true, litLightLevel);
		}
	}

	/** 物品注册元数据。 */
	public record AicItemSpec(AicIdentifier id) {
		public AicItemSpec {
			Objects.requireNonNull(id, "id");
		}

		public static AicItemSpec of(AicIdentifier id) {
			return new AicItemSpec(id);
		}
	}

	/** 创造物品栏注册元数据。 */
	public record AicCreativeTabSpec(AicIdentifier id, String displayName, AicIdentifier iconItem) {
		public AicCreativeTabSpec {
			Objects.requireNonNull(id, "id");
			Objects.requireNonNull(displayName, "displayName");
			Objects.requireNonNull(iconItem, "iconItem");
		}

		public static AicCreativeTabSpec of(AicIdentifier id, String displayName, AicIdentifier iconItem) {
			return new AicCreativeTabSpec(id, displayName, iconItem);
		}
	}

	/**
	 * 渲染元数据：视觉模型 id、LIT 切换、风扇/动态部件。
	 *
	 * <p>Baseline 不 import Flywheel；具体 PartialModel 装配在 Adapter。</p>
	 */
	public record AicVisualSpec(
			AicIdentifier bodyModel,
			AicIdentifier litBodyModel,
			AicIdentifier fanModel,
			double fanPivotX,
			double fanPivotY,
			double fanPivotZ,
			double fanSpeedRadiansPerTick) {
		public AicVisualSpec {
			Objects.requireNonNull(bodyModel, "bodyModel");
			Objects.requireNonNull(litBodyModel, "litBodyModel");
		}

		public static AicVisualSpec of(AicIdentifier bodyModel, AicIdentifier litBodyModel) {
			return new AicVisualSpec(bodyModel, litBodyModel, null, 0.5, 0.5, 0.5, 0.0);
		}

		public static AicVisualSpec withFan(AicIdentifier bodyModel, AicIdentifier litBodyModel, AicIdentifier fanModel,
				double pivotX, double pivotY, double pivotZ, double speedRadiansPerTick) {
			return new AicVisualSpec(bodyModel, litBodyModel, fanModel, pivotX, pivotY, pivotZ, speedRadiansPerTick);
		}
	}

	/**
	 * 音效元数据占位。
	 *
	 * <p>音源框架接入前不实现；未来机器定义可声明音效事件/发声点。</p>
	 */
	public record AicSoundSpec(AicIdentifier ambientSoundEvent, AicIdentifier workSoundEvent) {
		public static AicSoundSpec none() {
			return new AicSoundSpec(null, null);
		}
	}

	private final AicIdentifier id;
	private final String defaultName;
	private final AicBlockSpec block;
	private final AicItemSpec item;
	private final AicCreativeTabSpec creativeTab;
	private final List<AicPortSpec> ports;
	private final List<AicIdentifier> recipeTypes;
	private final AicMachineBehavior behavior;
	private final AicVisualSpec visual;
	private final AicSoundSpec sound;

	private AicMachineDefinition(Builder builder) {
		this.id = Objects.requireNonNull(builder.id, "id");
		this.defaultName = builder.defaultName != null ? builder.defaultName : id.path();
		this.block = builder.block;
		this.item = builder.item;
		this.creativeTab = builder.creativeTab;
		this.ports = List.copyOf(builder.ports);
		this.recipeTypes = List.copyOf(builder.recipeTypes);
		this.behavior = builder.behavior;
		this.visual = builder.visual;
		this.sound = builder.sound != null ? builder.sound : AicSoundSpec.none();
	}

	public static Builder builder(AicIdentifier id) {
		return new Builder(id);
	}

	public AicIdentifier id() {
		return id;
	}

	public String defaultName() {
		return defaultName;
	}

	/** 方块元数据；不注册方块时为 {@code null}。 */
	public AicBlockSpec block() {
		return block;
	}

	/** 物品元数据；不注册物品时为 {@code null}。 */
	public AicItemSpec item() {
		return item;
	}

	/** 创造物品栏元数据；不注册时为 {@code null}。 */
	public AicCreativeTabSpec creativeTab() {
		return creativeTab;
	}

	public List<AicPortSpec> ports() {
		return ports;
	}

	public List<AicIdentifier> recipeTypes() {
		return recipeTypes;
	}

	public AicMachineBehavior behavior() {
		return behavior;
	}

	public AicVisualSpec visual() {
		return visual;
	}

	public AicSoundSpec sound() {
		return sound;
	}

	/** 按角色收集声明的资源类型（去重、保序）。 */
	public List<AicResourceType> resourceTypesFor(PortRole role) {
		List<AicResourceType> result = new ArrayList<>();
		for (AicPortSpec port : ports) {
			if (port.role() == role) {
				for (AicResourceType type : port.resourceTypes()) {
					if (!result.contains(type)) {
						result.add(type);
					}
				}
			}
		}
		return List.copyOf(result);
	}

	@Override
	public String toString() {
		return "AicMachineDefinition[" + id + "]";
	}

	/** 机器定义构造器。 */
	public static final class Builder {
		private final AicIdentifier id;
		private String defaultName;
		private AicBlockSpec block;
		private AicItemSpec item;
		private AicCreativeTabSpec creativeTab;
		private final List<AicPortSpec> ports = new ArrayList<>();
		private final List<AicIdentifier> recipeTypes = new ArrayList<>();
		private AicMachineBehavior behavior;
		private AicVisualSpec visual;
		private AicSoundSpec sound;

		private Builder(AicIdentifier id) {
			this.id = Objects.requireNonNull(id, "id");
		}

		/** 默认名（翻译键或显示名）。 */
		public Builder defaultName(String defaultName) {
			this.defaultName = Objects.requireNonNull(defaultName, "defaultName");
			return this;
		}

		/** 声明方块注册。 */
		public Builder block(AicBlockSpec block) {
			this.block = Objects.requireNonNull(block, "block");
			return this;
		}

		/** 声明物品注册（id 与机器 id 相同）。 */
		public Builder item() {
			this.item = AicItemSpec.of(id);
			return this;
		}

		public Builder item(AicItemSpec item) {
			this.item = Objects.requireNonNull(item, "item");
			return this;
		}

		public Builder creativeTab(AicCreativeTabSpec creativeTab) {
			this.creativeTab = Objects.requireNonNull(creativeTab, "creativeTab");
			return this;
		}

		/** 声明一个端口及其接受的资源类型。 */
		public Builder port(PortRole role, AicResourceType... resourceTypes) {
			this.ports.add(AicPortSpec.of(role, resourceTypes));
			return this;
		}

		/** 声明可处理的配方类型（按声明顺序回退）。 */
		public Builder recipeTypes(AicIdentifier... recipeTypes) {
			for (AicIdentifier recipeType : recipeTypes) {
				this.recipeTypes.add(Objects.requireNonNull(recipeType, "recipeType"));
			}
			return this;
		}

		/** 挂载机器行为（状态机/tick/燃料/速度执行逻辑）。 */
		public Builder behavior(AicMachineBehavior behavior) {
			this.behavior = Objects.requireNonNull(behavior, "behavior");
			return this;
		}

		public Builder visual(AicVisualSpec visual) {
			this.visual = Objects.requireNonNull(visual, "visual");
			return this;
		}

		public Builder sound(AicSoundSpec sound) {
			this.sound = Objects.requireNonNull(sound, "sound");
			return this;
		}

		public AicMachineDefinition build() {
			return new AicMachineDefinition(this);
		}
	}
}
