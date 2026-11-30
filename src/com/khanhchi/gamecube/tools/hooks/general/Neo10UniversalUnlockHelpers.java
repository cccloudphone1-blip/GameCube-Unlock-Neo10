package com.khanhchi.gamecube.tools.hooks.general;

import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import io.github.libxposed.api.XposedInterface;
import java.util.HashMap;
import java.util.Map;

/**
 * Shared Xposed hooking primitives and synthetic MEMC entity builders.
 */
final class Neo10UniversalUnlockHelpers {

    private Neo10UniversalUnlockHelpers() {}

    static void hookAlwaysTrue(HookRuntime hookRuntime, String cls, String method, Class<?>... params) {
        try {
            hookRuntime.hook(cls, method, Boolean.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Boolean.TRUE;
                }
            }, params);
            hookRuntime.log("[Neo10Unlock] Hooked " + cls + "." + method + " -> TRUE");
        } catch (Throwable th) {
            hookRuntime.error("hook_" + cls + "_" + method, th);
        }
    }

    static void hookAlwaysFalse(HookRuntime hookRuntime, String cls, String method, Class<?>... params) {
        try {
            hookRuntime.hook(cls, method, Boolean.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Boolean.FALSE;
                }
            }, params);
            hookRuntime.log("[Neo10Unlock] Hooked " + cls + "." + method + " -> FALSE");
        } catch (Throwable th) {
            hookRuntime.error("hook_false_" + cls + "_" + method, th);
        }
    }

    static void hookEmptyString(HookRuntime hookRuntime, String cls, String method, Class<?>... params) {
        try {
            hookRuntime.hook(cls, method, String.class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return "";
                }
            }, params);
            hookRuntime.log("[Neo10Unlock] Hooked " + cls + "." + method + " -> EMPTY STRING");
        } catch (Throwable th) {
            hookRuntime.error("hook_empty_" + cls + "_" + method, th);
        }
    }

    static Class<?> resolveFrameEntityClass(HookRuntime hookRuntime) {
        if (hookRuntime.type("of.h") != null) {
            Class<?> cdCls = hookRuntime.type("cd.b");
            if (cdCls != null) return cdCls;
        }
        Class<?> qbCls = hookRuntime.type("qb.b");
        if (qbCls != null) return qbCls;
        return hookRuntime.type("oa.b");
    }

    static void hookSyntheticOaB(final HookRuntime hookRuntime, String cls, String method, Class<?>... params) {
        try {
            Class<?> returnType = resolveFrameEntityClass(hookRuntime);
            if (returnType != null) {
                hookRuntime.hook(cls, method, returnType, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        Object objProceed = chain.proceed();
                        if (objProceed != null) {
                            return objProceed;
                        }
                        String pkg = "";
                        if (chain.getArg(0) instanceof String) {
                            pkg = (String) chain.getArg(0);
                        }
                        return createSyntheticOaB(hookRuntime, pkg);
                    }
                }, params);
                hookRuntime.log("[Neo10Unlock] Hooked " + cls + "." + method + " -> synthetic " + returnType.getName());
            }
        } catch (Throwable th) {
            hookRuntime.error("hook_oaB_" + cls + "_" + method, th);
        }
    }

    static Object createSyntheticOaB(HookRuntime hookRuntime, String pkg) {
        try {
            Class<?> entityCls = resolveFrameEntityClass(hookRuntime);
            if (entityCls != null) {
                Object obj = entityCls.getConstructor(new Class[0]).newInstance(new Object[0]);
                if ("oa.b".equals(entityCls.getName())) {
                    try {
                        entityCls.getMethod("l", Integer.TYPE).invoke(obj, 0);
                        entityCls.getMethod("m", Boolean.TYPE).invoke(obj, Boolean.TRUE);
                        entityCls.getMethod("k", Integer.TYPE).invoke(obj, 1);
                    } catch (Throwable ignored) {}
                } else {
                    try {
                        entityCls.getMethod("l", Integer.TYPE).invoke(obj, 0);
                        entityCls.getMethod("o", Boolean.TYPE).invoke(obj, Boolean.TRUE);
                        entityCls.getMethod("m", Integer.TYPE).invoke(obj, 1);
                        entityCls.getMethod("p", String.class).invoke(obj, pkg != null ? pkg : "");
                        entityCls.getMethod("q", Boolean.TYPE).invoke(obj, Boolean.TRUE);
                    } catch (Throwable ignored) {}
                }
                return obj;
            }
        } catch (Throwable th) {
            hookRuntime.error("createSyntheticOaB", th);
        }
        return null;
    }

    static Map<Integer, Map<String, String>> createSafeTipMap() {
        Map<Integer, Map<String, String>> tipMap = new HashMap<>();
        int[] fpsKeys = new int[]{-1, 0, 30, 40, 45, 48, 60, 72, 90, 120, 144};
        for (int fps : fpsKeys) {
            Map<String, String> subMap = new HashMap<>();
            subMap.put("tipStringName", "high_frame_rate");
            subMap.put("tipString", (fps > 0 ? fps : 144) + " FPS");
            tipMap.put(Integer.valueOf(fps), subMap);
        }
        return tipMap;
    }
}
