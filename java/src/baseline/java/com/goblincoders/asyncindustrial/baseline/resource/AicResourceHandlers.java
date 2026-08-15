// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.baseline.resource;

/**
 * {@link AicResourceHandler} 工厂工具。
 */
public final class AicResourceHandlers {
	private AicResourceHandlers() {
	}

	/** 永远为空的资源句柄。 */
	public static AicResourceHandler empty() {
		return EmptyHandler.INSTANCE;
	}

	private enum EmptyHandler implements AicResourceHandler {
		INSTANCE;

		@Override
		public int size() {
			return 0;
		}

		@Override
		public AicResource getResource(int index) {
			throw new IndexOutOfBoundsException(index);
		}

		@Override
		public long getAmount(int index) {
			throw new IndexOutOfBoundsException(index);
		}

		@Override
		public long getCapacity(int index, AicResource resource) {
			return 0L;
		}

		@Override
		public boolean isValid(int index, AicResource resource) {
			return false;
		}

		@Override
		public long insert(int index, AicResource resource, long amount, AicTransaction transaction) {
			return amount;
		}

		@Override
		public AicResource extract(int index, AicResource resource, long amount, AicTransaction transaction) {
			throw new IndexOutOfBoundsException(index);
		}
	}
}
