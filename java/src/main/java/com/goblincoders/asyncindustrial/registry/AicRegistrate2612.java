// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.registry;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import com.goblincoders.asyncindustrial.adapter.AicIdentifierMappings;
import com.goblincoders.asyncindustrial.adapter.AicMachineAdapter;
import com.goblincoders.asyncindustrial.adapter.AicMachineAdapterRegistry;
import com.goblincoders.asyncindustrial.baseline.AicIdentifier;
import com.goblincoders.asyncindustrial.baseline.machine.AicMachineDefinition;
import com.goblincoders.asyncindustrial.baseline.registration.AicBlockRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicCreativeTabRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicItemRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicMachineRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRecipeRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRecipeTypeRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistrar;
import com.goblincoders.asyncindustrial.baseline.registration.AicRegistryEntry;
import com.tterrag.registrate.AbstractRegistrate;
import com.tterrag.registrate.util.entry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import java.util.function.Supplier;

/**
 * 26.1.2 注册落地：{@code AicRegistrate2612 extends AbstractRegistrate}。
 *
 * <p>把 {@link AicIdentifier} 自动翻译成 26.1.2 的 {@code Identifier}，
 * 实现 Baseline 的 {@link AicRegistrar}；具体机器经
 * {@link AicMachineAdapterRegistry} 分派注册。</p>
 */
public final class AicRegistrate2612 extends AbstractRegistrate<AicRegistrate2612> implements AicRegistrar {
	private AicRegistrate2612() {
		super(AsyncIndustrialCore.MOD_ID);
	}

	public static AicRegistrate2612 create() {
		return new AicRegistrate2612();
	}

	public Identifier identifier(AicIdentifier id) {
		return AicIdentifierMappings.toMc(id);
	}

	@Override
	public AicBlockRegistrar blocks() {
		return this::registerBlock;
	}

	private AicRegistryEntry<?> registerBlock(AicIdentifier id, Supplier<?> factory) {
		var entry = block(id.path(), properties -> (net.minecraft.world.level.block.Block) factory.get()).register();
		return wrap(id, entry);
	}

	@Override
	public AicItemRegistrar items() {
		return this::registerItem;
	}

	private AicRegistryEntry<?> registerItem(AicIdentifier id, Supplier<?> factory) {
		var entry = item(id.path(), properties -> (net.minecraft.world.item.Item) factory.get()).register();
		return wrap(id, entry);
	}

	@Override
	public AicCreativeTabRegistrar creativeTabs() {
		return (id, displayName, iconSupplier) -> wrap(id, defaultCreativeTab(id.path(), builder -> {
			builder.title(Component.translatable(displayName));
			builder.icon(() -> (net.minecraft.world.item.ItemStack) iconSupplier.get());
		}).register());
	}

	@Override
	public AicRecipeTypeRegistrar recipeTypes() {
		return (id, factory) -> {
			var entry = simple(id.path(), Registries.RECIPE_TYPE,
					() -> (net.minecraft.world.item.crafting.RecipeType<?>) factory.get());
			return wrap(id, entry);
		};
	}

	@Override
	public AicRecipeRegistrar recipes() {
		// 配方注册走数据包（JSON 资源/镜像声明），本落地不提供注册表式注册
		return (id, recipeTypeId, factory) -> {
			throw new UnsupportedOperationException("配方注册由数据包资源提供: " + id);
		};
	}

	@Override
	public AicRegistryEntry<?> registerMachine(AicMachineDefinition definition) {
		AicMachineAdapter adapter = AicMachineAdapterRegistry.find(definition.id())
				.orElseThrow(() -> new IllegalStateException("未注册机器适配器: " + definition.id()));
		return adapter.register(this, definition);
	}

	private <R, T extends R> AicRegistryEntry<T> wrap(AicIdentifier id, RegistryEntry<R, T> entry) {
		return new AicRegistryEntry<>() {
			@Override
			public AicIdentifier id() {
				return id;
			}

			@Override
			public T get() {
				return entry.get();
			}
		};
	}
}
