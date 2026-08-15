// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

/**
 * 一次配置变更事件（只含 API 表面所需信息，不泄漏内部类型）。
 */
public record AicConfigChange(String id, Object oldValue, Object newValue) {
}
