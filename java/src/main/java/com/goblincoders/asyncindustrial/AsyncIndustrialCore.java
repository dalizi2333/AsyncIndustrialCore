// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AsyncIndustrialCore - NeoForge 机器框架库 Mod 主入口
 *
 * <p>本模块采用 Apache-2.0 协议开源，允许自由 fork、mixin 扩展。</p>
 * <p>.NET 核心引擎受 BSL 1.1 保护，详见 dotnet/LICENSE。</p>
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
        modEventBus.addListener(this::commonSetup);
        LOGGER.info("AsyncIndustrialCore initializing...");
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        LOGGER.info("AsyncIndustrialCore common setup complete.");
    }
}
