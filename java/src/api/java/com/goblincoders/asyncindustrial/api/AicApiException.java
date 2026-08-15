// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

/**
 * API 层反射/代理访问失败时抛出的运行时异常。
 *
 * <p>通常表示运行环境缺少 Baseline/Adapter，或跨层方法签名发生变化
 * （版本不匹配）。</p>
 */
public class AicApiException extends RuntimeException {
	public AicApiException(String message) {
		super(message);
	}

	public AicApiException(String message, Throwable cause) {
		super(message, cause);
	}
}
