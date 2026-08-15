// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

/**
 * AIC 反射式 API 入口。
 *
 * <p>API 是稳定外部表面，面向 Java 附属 mod：通过反射/代理访问 Baseline，
 * 不泄漏内部类，可单独打包（{@code :java:apiJar}）。本 source set 禁止
 * import 任何兄弟内部包，由 {@code :java:apiCheck} 强制。</p>
 *
 * <p>当前可用表面：</p>
 * <ul>
 *   <li>{@link #config()}：配置注册/读取/监听</li>
 *   <li>{@link #wrappers()}：TS wrapper 能力扩展点（占位）</li>
 * </ul>
 */
public final class AicApi {
	/** AIC API 版本（与 mod 版本解耦，独立演进）。 */
	public static final String VERSION = "0.1.0";

	private static final String BASELINE_MARKER = "com.goblincoders.asyncindustrial.baseline.AicIdentifier";

	private static final class Holder {
		private static final AicApi INSTANCE = new AicApi();
	}

	private AicApi() {
	}

	public static AicApi instance() {
		return Holder.INSTANCE;
	}

	public String version() {
		return VERSION;
	}

	/**
	 * 运行环境是否包含 Baseline（通过类名反射探测，不引入编译期依赖）。
	 */
	public boolean isBaselinePresent() {
		try {
			Class.forName(BASELINE_MARKER, false, AicApi.class.getClassLoader());
			return true;
		} catch (ClassNotFoundException e) {
			return false;
		}
	}

	/**
	 * 配置访问表面。Baseline 不可用时返回的句柄在调用时抛出
	 * {@link AicApiException}。
	 */
	public AicConfigAccess config() {
		return AicConfigAccess.instance();
	}

	/** TS wrapper 能力扩展点（当前为 API 侧占位注册表）。 */
	public AicWrapperRegistry wrappers() {
		return AicWrapperRegistry.instance();
	}
}
