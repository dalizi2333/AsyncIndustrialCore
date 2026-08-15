// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.smoke;

import com.goblincoders.asyncindustrial.AsyncIndustrialCore;
import com.goblincoders.asyncindustrial.config.AicConfigAdapter2612;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/**
 * 无头冒烟测试（仅 {@code runServerSmoke} 的 smoke source set 提供）。
 *
 * <p>服务端启动完成后自动校验 AIC 关键注册项（熔炉方块/物品/方块实体）与
 * 配置管理器可用性，打印 {@code AIC SMOKE PASS/FAIL} 后自行 {@code halt}，
 * 让自动化不需要依赖外部 timeout 杀进程。普通 {@code runServer} 不含本类。</p>
 */
public final class AicSmoke {
	private static final Identifier FURNACE = Identifier.fromNamespaceAndPath(AsyncIndustrialCore.MOD_ID, "furnace");

	private AicSmoke() {
	}

	/** main 在 mod 构造期反射调用；正常发布/交互运行不加载本类。 */
	public static void install() {
		NeoForge.EVENT_BUS.addListener(AicSmoke::onServerStarted);
	}

	private static void onServerStarted(ServerStartedEvent event) {
		MinecraftServer server = event.getServer();
		boolean block = BuiltInRegistries.BLOCK.containsKey(FURNACE);
		boolean item = BuiltInRegistries.ITEM.containsKey(FURNACE);
		boolean blockEntity = BuiltInRegistries.BLOCK_ENTITY_TYPE.containsKey(FURNACE);
		boolean config = AicConfigAdapter2612.manager() != null;

		AsyncIndustrialCore.LOGGER.info("AIC SMOKE CHECK: block={} item={} blockEntity={} config={}",
				block, item, blockEntity, config);
		if (block && item && blockEntity && config) {
			AsyncIndustrialCore.LOGGER.info("AIC SMOKE PASS");
			// 延迟 3 秒让启动日志落盘、存档完成，再自行停机（退出码 0）
			CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS)
					.execute(() -> server.execute(() -> server.halt(false)));
		} else {
			AsyncIndustrialCore.LOGGER.error("AIC SMOKE FAIL");
			server.halt(true);
		}
	}
}
