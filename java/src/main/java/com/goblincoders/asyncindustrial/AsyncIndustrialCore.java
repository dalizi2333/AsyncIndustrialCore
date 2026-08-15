// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial;

import com.goblincoders.asyncindustrial.adapter.AicSmokeBootstrap;
import com.goblincoders.asyncindustrial.adapter.AicTestModBootstrap;
import com.goblincoders.asyncindustrial.client.AicClient;
import com.goblincoders.asyncindustrial.config.AicConfigAdapter2612;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AsyncIndustrialCore - NeoForge 机器框架库 Mod 主入口。
 *
 * <p>本模块采用 Apache-2.0 协议开源，允许自由 fork、mixin 扩展。</p>
 * <p>.NET 核心引擎受 BSL 1.1 保护，详见 dotnet/LICENSE。</p>
 *
 * <p>架构（基线抽象）：</p>
 * <ul>
 *   <li>Baseline：纯 Java 原生核心（不依赖 MC/NeoForge）</li>
 *   <li>main：26.1.2 Adapter（Registrate / Configuration / Flywheel 装配）</li>
 *   <li>testMod：示例/测试机器（强化熔炉，反射式加载，正式 jar 不含）</li>
 * </ul>
 *
 * <p>版本策略：</p>
 * <ul>
 *   <li>主开发版本：Minecraft 26.1.2 + NeoForge</li>
 *   <li>基准设计目标：Minecraft 26.3+（内部接口命名与架构以此为准）</li>
 *   <li>分支版本：Minecraft 1.21.1 + NeoForge</li>
 *   <li>保留版本：Minecraft 1.20.1 + Forge（网易特供）</li>
 * </ul>
 */
@Mod(AsyncIndustrialCore.MOD_ID)
public class AsyncIndustrialCore {

	public static final String MOD_ID = "asyncindustrial";
	public static final Logger LOGGER = LoggerFactory.getLogger(AsyncIndustrialCore.class);

	public AsyncIndustrialCore(IEventBus modEventBus) {
		// 配置抽象落地（Configuration 库持久化桥接 + Baseline 配置管理器）
		AicConfigAdapter2612.initialize();

		// 无头冒烟（仅 runServerSmoke 设置 aic.smoke.enabled=true，正常运行零影响）
		AicSmokeBootstrap.installIfEnabled();

		// 示例/测试机器通过反射加载（testMod 不在正式 jar 时自动跳过）
		AicTestModBootstrap.registerIfPresent(modEventBus);

		if (FMLEnvironment.getDist() == Dist.CLIENT) {
			// 构造期尽早触发 testMod 客户端类静态初始化：PartialModel 必须在
			// ModelEvent.RegisterStandalone 前创建，随后再挂 FMLClientSetupEvent
			AicTestModBootstrap.registerClientModelsEarly();
			modEventBus.addListener(AicClient::onClientSetup);
		}

		modEventBus.addListener(this::commonSetup);
		LOGGER.info("AsyncIndustrialCore initializing...");
	}

	private void commonSetup(final FMLCommonSetupEvent event) {
		LOGGER.info("AsyncIndustrialCore common setup complete.");
	}
}
