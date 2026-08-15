// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

import java.util.Objects;

/**
 * 注册表镜像：物品/流体/配方类型/配方/数据组件的中立只读快照。
 *
 * <p>.NET 后端与 TS 需要读取 AIC 世界里“所有相关注册内容”，
 * 包括其他 mod 注册的；Adapter 负责填充，本层不直接碰 MC 注册表。</p>
 */
public final class AicRegistryMirror {
	/** 空镜像。 */
	public static final AicRegistryMirror EMPTY = builder().build();

	private final AicRegistryView<AicItemInfo> items;
	private final AicRegistryView<AicFluidInfo> fluids;
	private final AicRegistryView<AicRecipeTypeInfo> recipeTypes;
	private final AicRegistryView<AicRecipeInfo> recipes;
	private final AicRegistryView<AicDataComponentInfo> dataComponents;

	private AicRegistryMirror(Builder builder) {
		this.items = Objects.requireNonNull(builder.items, "items");
		this.fluids = Objects.requireNonNull(builder.fluids, "fluids");
		this.recipeTypes = Objects.requireNonNull(builder.recipeTypes, "recipeTypes");
		this.recipes = Objects.requireNonNull(builder.recipes, "recipes");
		this.dataComponents = Objects.requireNonNull(builder.dataComponents, "dataComponents");
	}

	public static Builder builder() {
		return new Builder();
	}

	public AicRegistryView<AicItemInfo> items() {
		return items;
	}

	public AicRegistryView<AicFluidInfo> fluids() {
		return fluids;
	}

	public AicRegistryView<AicRecipeTypeInfo> recipeTypes() {
		return recipeTypes;
	}

	public AicRegistryView<AicRecipeInfo> recipes() {
		return recipes;
	}

	public AicRegistryView<AicDataComponentInfo> dataComponents() {
		return dataComponents;
	}

	/** 镜像构造器；未设置的视图为空。 */
	public static final class Builder {
		private AicRegistryView<AicItemInfo> items = AicRegistryView.empty();
		private AicRegistryView<AicFluidInfo> fluids = AicRegistryView.empty();
		private AicRegistryView<AicRecipeTypeInfo> recipeTypes = AicRegistryView.empty();
		private AicRegistryView<AicRecipeInfo> recipes = AicRegistryView.empty();
		private AicRegistryView<AicDataComponentInfo> dataComponents = AicRegistryView.empty();

		public Builder items(AicRegistryView<AicItemInfo> items) {
			this.items = Objects.requireNonNull(items, "items");
			return this;
		}

		public Builder fluids(AicRegistryView<AicFluidInfo> fluids) {
			this.fluids = Objects.requireNonNull(fluids, "fluids");
			return this;
		}

		public Builder recipeTypes(AicRegistryView<AicRecipeTypeInfo> recipeTypes) {
			this.recipeTypes = Objects.requireNonNull(recipeTypes, "recipeTypes");
			return this;
		}

		public Builder recipes(AicRegistryView<AicRecipeInfo> recipes) {
			this.recipes = Objects.requireNonNull(recipes, "recipes");
			return this;
		}

		public Builder dataComponents(AicRegistryView<AicDataComponentInfo> dataComponents) {
			this.dataComponents = Objects.requireNonNull(dataComponents, "dataComponents");
			return this;
		}

		public AicRegistryMirror build() {
			return new AicRegistryMirror(this);
		}
	}
}
