package com.khanhchi.gamecube.tools.hooks.general;

import android.util.Log;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Executable;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Xposed hooks injected into com.vivo.gamewatch (via ThermalWatchHooks.install)
 * so InterpolatedFpsAdjuster (j0.l) forwards 0x102 MEMC requests to NovaUsecaseControllerV3
 * for ALL games and non-game apps (Browser, TikTok, etc.) added to Game Space.
 */
public final class Neo10UniversalUnlockGameWatch {

    private static final String TAG = "Neo10GameWatchMEMC";

    private Neo10UniversalUnlockGameWatch() {}

    public static void install(Object thermalWatchHooks) {
        if (thermalWatchHooks == null) return;
        try {
            Field modField = thermalWatchHooks.getClass().getDeclaredField("module");
            modField.setAccessible(true);
            Object module = modField.get(thermalWatchHooks);

            Field loaderField = thermalWatchHooks.getClass().getDeclaredField("loader");
            loaderField.setAccessible(true);
            ClassLoader loader = (ClassLoader) loaderField.get(thermalWatchHooks);

            if (module == null || loader == null) return;

            Class<?> lCls = null;
            try {
                lCls = Class.forName("j0.l", false, loader);
            } catch (Throwable ignored) {}
            if (lCls == null) {
                Log.w(TAG, "j0.l not found in com.vivo.gamewatch");
                return;
            }

            Method hookMethod = module.getClass().getMethod("hook", Executable.class);

            // 1. B0() -> false (never disable SoC/Nova MEMC)
            hookBooleanConst(module, hookMethod, lCls, "B0", false);

            // 2. y0(double, boolean) -> false (CRITICAL: true means thermal cutoff & early return before z0/A0!)
            hookBooleanConst(module, hookMethod, lCls, "y0", false, Double.TYPE, Boolean.TYPE);

            // 3. a0(int) -> true & b0(int) -> true (allow all MEMC modes and 120/144 target FPS)
            hookBooleanConst(module, hookMethod, lCls, "a0", true, Integer.TYPE);
            hookBooleanConst(module, hookMethod, lCls, "b0", true, Integer.TYPE);

            // 4. Y(int, int, j0.l$c) -> true when c.a == 1 (bypass game/eco whitelist check)
            try {
                Class<?> cCls = Class.forName("j0.l$c", false, loader);
                Method mY = lCls.getDeclaredMethod("Y", Integer.TYPE, Integer.TYPE, cCls);
                invokeHook(module, hookMethod, mY, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        Object cObj = chain.getArg(2);
                        if (getIntField(cObj, "a", 0) == 1) {
                            return Boolean.TRUE;
                        }
                        return chain.proceed();
                    }
                });

                // 5. N(j0.l$c) -> true when c.a == 1 (bypass pid/whitelist check)
                Method mN = lCls.getDeclaredMethod("N", cCls);
                invokeHook(module, hookMethod, mN, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        Object cObj = chain.getArg(0);
                        if (getIntField(cObj, "a", 0) == 1) {
                            return Boolean.TRUE;
                        }
                        return chain.proceed();
                    }
                });

                // 6. A0(int, int, j0.l$c, boolean) -> force P=true, i0=false, M=false, G="nova", clear stale D when enabling
                Method mA0 = lCls.getDeclaredMethod("A0", Integer.TYPE, Integer.TYPE, cCls, Boolean.TYPE);
                final Class<?> finalLCls = lCls;
                invokeHook(module, hookMethod, mA0, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        Object self = chain.getThisObject();
                        Object cObj = chain.getArg(2);
                        try {
                            int status = getIntField(cObj, "a", 0);
                            int gameIdx = getIntField(cObj, "b", -1);
                            int pid = getIntField(cObj, "c", 0);
                            int dfps = getIntField(cObj, "d", 0);
                            int fps = getIntField(cObj, "e", 0);
                            Log.i(TAG, "A0 called: status=" + status + " idx=" + gameIdx + " pid=" + pid + " dfps=" + dfps + " fps=" + fps);
                            setStaticBoolean(finalLCls, "i0", false);
                            if (self != null) {
                                setBooleanField(self, "P", true);
                                setBooleanField(self, "M", false);
                                Object gVal = getObjectField(self, "G");
                                if (!(gVal instanceof String) || ((String) gVal).isEmpty()) {
                                    setObjectField(self, "G", "nova");
                                }
                                if (status == 1) {
                                    setObjectField(self, "D", null);
                                }
                            }
                        } catch (Throwable ignored) {}
                        return chain.proceed();
                    }
                });

                // 7. x0(j0.l$c, boolean) -> log 0x102 dispatch
                try {
                    Method mX0 = lCls.getDeclaredMethod("x0", cCls, Boolean.TYPE);
                    invokeHook(module, hookMethod, mX0, new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            Object cObj = chain.getArg(0);
                            Log.i(TAG, "x0 dispatching 0x102: status=" + getIntField(cObj, "a", 0)
                                    + " pid=" + getIntField(cObj, "c", 0)
                                    + " dfps=" + getIntField(cObj, "d", 0)
                                    + " fps=" + getIntField(cObj, "e", 0));
                            return chain.proceed();
                        }
                    });
                } catch (Throwable tX0) {
                    Log.w(TAG, "Skip hook x0: " + tX0.getMessage());
                }
                Log.i(TAG, "Hooked j0.l (B0, y0=false, a0, b0, Y, N, A0, x0) in com.vivo.gamewatch");
            } catch (Throwable t) {
                Log.e(TAG, "Failed hooking j0.l$c methods", t);
            }
        } catch (Throwable t) {
            Log.e(TAG, "Failed installing Neo10UniversalUnlockGameWatch", t);
        }
    }

    private static void hookBooleanConst(Object module, Method hookMethod, Class<?> cls, String name, final boolean value, Class<?>... params) {
        try {
            Method m = cls.getDeclaredMethod(name, params);
            invokeHook(module, hookMethod, m, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Boolean.valueOf(value);
                }
            });
        } catch (Throwable t) {
            Log.w(TAG, "Skip hook " + cls.getName() + "." + name + ": " + t.getMessage());
        }
    }

    private static void invokeHook(Object module, Method hookMethod, Executable target, XposedInterface.Hooker hooker) throws Throwable {
        Object builder = hookMethod.invoke(module, target);
        Method interceptMethod = builder.getClass().getMethod("intercept", XposedInterface.Hooker.class);
        interceptMethod.invoke(builder, hooker);
    }

    private static int getIntField(Object obj, String name, int def) {
        if (obj == null) return def;
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(obj);
        } catch (Throwable ignored) {
            return def;
        }
    }

    private static Object getObjectField(Object obj, String name) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            return f.get(obj);
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static void setObjectField(Object obj, String name, Object val) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.set(obj, val);
        } catch (Throwable ignored) {}
    }

    private static void setBooleanField(Object obj, String name, boolean val) {
        try {
            Field f = obj.getClass().getDeclaredField(name);
            f.setAccessible(true);
            f.setBoolean(obj, val);
        } catch (Throwable ignored) {}
    }

    private static void setStaticBoolean(Class<?> cls, String name, boolean val) {
        try {
            Field f = cls.getDeclaredField(name);
            f.setAccessible(true);
            f.setBoolean(null, val);
        } catch (Throwable ignored) {}
    }
}
