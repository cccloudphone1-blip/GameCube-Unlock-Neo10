package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import android.text.TextUtils;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import com.khanhchi.gamecube.tools.hooks.profiles.ProfileCopies;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Super Resolution (VSR) unlock hooks and dynamic SR profile synthesizer (OS6 + OS7).
 */
final class Neo10UniversalUnlockVsr {

    private Neo10UniversalUnlockVsr() {}

    static void installVsrHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (isOs7) {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.o0", "i");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "y0", Context.class, String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "u0", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "ni.c", "r", String.class);

            try {
                hookRuntime.hook("com.vivo.gameassistant.utils.i0", "k1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        try {
                            injectSrProfile(hookRuntime, (String) chain.getArg(1));
                        } catch (Throwable ignored) {}
                        return Boolean.TRUE;
                    }
                }, Context.class, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 i0.k1(Context, String) -> TRUE & inject SR profile");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_i0_k1", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "L1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked OS7 m.L1() -> FALSE (bypasses monster+ requirement)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_m_L1", th);
            }
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.m", "M1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.r", "e");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.r", "f", String.class);
        } else {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.i0", "i");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.e0", "r0", Context.class, String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.e0", "n0", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qf.c", "r", String.class);

            try {
                hookRuntime.hook("com.vivo.gameassistant.utils.e0", "b1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        try {
                            injectSrProfile(hookRuntime, (String) chain.getArg(1));
                        } catch (Throwable ignored) {}
                        return Boolean.TRUE;
                    }
                }, Context.class, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 e0.b1(Context, String) -> TRUE & inject SR profile");
            } catch (Throwable th) {
                hookRuntime.error("neo10_e0_b1", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "p1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked OS6 m.p1() -> FALSE (bypasses monster+ requirement)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_m_p1", th);
            }
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.m", "q1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.q", "e");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.superresolution.q", "f", String.class);
        }
    }

    @SuppressWarnings("unchecked")
    static void injectSrProfile(HookRuntime hookRuntime, String str) {
        try {
            if (TextUtils.isEmpty(str)) return;

            Class<?> srListCls = hookRuntime.type("zc.f");
            String srEntityName = "zc.e";
            if (srListCls == null) {
                srListCls = hookRuntime.type("nb.f");
                srEntityName = "nb.e";
            }
            if (srListCls != null) {
                List list = (List) srListCls.getField("a").get(null);
                if (list != null) {
                    for (Object obj : list) {
                        if (obj != null) {
                            try {
                                Method m = obj.getClass().getMethod("s", new Class[0]);
                                if (str.equals(m.invoke(obj, new Object[0]))) return;
                            } catch (Throwable ignored) {}
                        }
                    }
                    Class<?> srEntityCls = hookRuntime.type(srEntityName);
                    Constructor<?> ctorSr = srEntityCls.getConstructor(
                        String.class, String.class, String.class, Integer.TYPE, Integer.TYPE,
                        Integer.TYPE, Integer.TYPE, Integer.TYPE, Double.TYPE, Double.TYPE,
                        Double.TYPE, Double.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE,
                        Integer.TYPE, String.class, String.class, Integer.TYPE, String.class,
                        Integer.TYPE
                    );
                    Object newSr = ctorSr.newInstance(
                        str, str, "vivo", 1, 60, 144, 60, 144,
                        Double.valueOf(48.0d), Double.valueOf(45.0d), Double.valueOf(52.0d), Double.valueOf(49.0d),
                        0, 60, 144, 1, "1", "", 0, "", 0
                    );
                    list.add(newSr);
                    hookRuntime.log("[Neo10Unlock] Synthesized SR profile (OS7 144 Max via " + srEntityName + ") for: " + str);
                    return;
                }
            }

            // Fallback OS 6 la.f / la.e
            Class<?> lafCls = hookRuntime.type("la.f");
            if (lafCls != null) {
                List list = (List) lafCls.getField("a").get(null);
                if (list == null) return;
                for (Object obj : list) {
                    if (obj != null) {
                        try {
                            Method m = obj.getClass().getMethod("q", new Class[0]);
                            if (str.equals(m.invoke(obj, new Object[0]))) return;
                        } catch (Throwable ignored) {}
                    }
                }
                Object objSr;
                if (!list.isEmpty() && (objSr = ProfileCopies.sr(list.get(0), str)) != null) {
                    list.add(objSr);
                    hookRuntime.log("[Neo10Unlock] Cloned SR profile for: " + str);
                } else {
                    list.add(hookRuntime.type("la.e").getConstructor(
                        String.class, String.class, String.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Double.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, String.class, String.class
                    ).newInstance(str, str, "vivo", 1, 60, 144, 60, 144, Double.valueOf(48.0d), Double.valueOf(45.0d), Double.valueOf(52.0d), Double.valueOf(49.0d), 0, 60, 144, 1, "1", ""));
                    hookRuntime.log("[Neo10Unlock] Synthesized SR profile (OS6 144 Max) for: " + str);
                }
            }
        } catch (Throwable th) {
            hookRuntime.error("injectSrProfile", th);
        }
    }
}
