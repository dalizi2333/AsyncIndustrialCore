// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

/**
 * AIC 反射式 API 入口（占位）。
 *
 * <p>API 是稳定外部表面，面向 Java 附属 mod：通过反射/代理访问 Baseline，
 * 不泄漏内部类，可以单独打包。本类目前只提供版本与能力探测，
 * 完整外部契约后续展开；本 source set 禁止 import {@code baseline} 内部类，
 * 由 {@code :java:apiCheck} 强制。</p>
 */
public final class AicApi {
	/** AIC API 版本。 */
	public static final String VERSION = "0.1.0";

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
			Class.forName("com.goblincoders.asyncindustrial.baseline.AicIdentifier", false, AicApi.class.getClassLoader());
			return true;
		} catch (ClassNotFoundException e) {
			return false;
		}
	}
}
