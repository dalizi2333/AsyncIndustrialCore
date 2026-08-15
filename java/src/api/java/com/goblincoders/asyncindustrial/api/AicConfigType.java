// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

/**
 * API 表面的配置值类型（语言中立，与 Baseline 配置树类型一一对应）。
 */
public enum AicConfigType {
	BOOLEAN,
	INT,
	LONG,
	DOUBLE,
	STRING,
	ENUM,
	LIST,
	MAP,
	CUSTOM,
}
