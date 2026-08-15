// SPDX-License-Identifier: Apache-2.0
// Copyright (c) 2026 GoblinTechMotive

package com.goblincoders.asyncindustrial.api;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;

/**
 * 反射访问 Baseline/Adapter 的内部工具（仅 JDK 依赖）。
 *
 * <p>所有跨层调用都走类名字符串 + 反射，编译期不产生任何内部 import；
 * 反射目标由 API 契约固定，签名变化时抛出 {@link AicApiException}。</p>
 */
final class ApiReflection {
	private ApiReflection() {
	}

	static Class<?> forName(String className) {
		try {
			return Class.forName(className, false, ApiReflection.class.getClassLoader());
		} catch (ClassNotFoundException e) {
			throw new AicApiException("运行环境缺少依赖类: " + className, e);
		}
	}

	static Object invokeStatic(Class<?> owner, String methodName, Class<?>[] parameterTypes, Object... arguments) {
		return invoke(null, owner, methodName, parameterTypes, arguments);
	}

	static Object invoke(Object target, Class<?> owner, String methodName, Class<?>[] parameterTypes, Object... arguments) {
		try {
			Method method = owner.getMethod(methodName, parameterTypes);
			return method.invoke(target, arguments);
		} catch (NoSuchMethodException e) {
			throw new AicApiException("API 与运行时版本不匹配: " + owner.getName() + "#" + methodName, e);
		} catch (IllegalAccessException e) {
			throw new AicApiException("反射访问被拒绝: " + owner.getName() + "#" + methodName, e);
		} catch (InvocationTargetException e) {
			Throwable cause = e.getCause() != null ? e.getCause() : e;
			throw new AicApiException("反射调用失败: " + owner.getName() + "#" + methodName + " -> " + cause, cause);
		}
	}

	static Object unwrapOptional(Object maybeOptional) {
		return maybeOptional instanceof java.util.Optional<?> optional ? optional.orElse(null) : maybeOptional;
	}
}
