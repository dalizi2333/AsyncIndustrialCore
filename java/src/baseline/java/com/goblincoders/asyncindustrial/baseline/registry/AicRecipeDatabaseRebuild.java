// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.registry;

/**
 * 镜像配方参与数据库重建的钩子（先定义，不急着实现）。
 */
@FunctionalInterface
public interface AicRecipeDatabaseRebuild {
	void rebuild(AicRegistryMirror mirror, AicRecipeMirrorDeclaration declaration);
}
