package com.khanhchi.gamecube.tools.hooks.general;

import android.content.ContentResolver;
import android.content.Context;
import android.provider.Settings;
import android.text.TextUtils;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import com.khanhchi.gamecube.tools.hooks.profiles.ProfileCopies;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Frame Interpolation (MEMC) 144 FPS hooks and frame profile synthesis (OS6 + OS7).
 */
final class Neo10UniversalUnlockMemc {

    private Neo10UniversalUnlockMemc() {}

    static void installMemcHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (isOs7) {
            installOs7Memc(hookRuntime);
        } else {
            installOs6Memc(hookRuntime);
        }
    }

    private static void installOs7Memc(final HookRuntime hookRuntime) {
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "w0", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "v0", String.class);
        try {
            Class<?> clsFunc = hookRuntime.type("com.vivo.common.supportlist.pojo.ConfiguredFunction");
            if (clsFunc != null) {
                hookRuntime.hook("com.vivo.gameassistant.utils.i0", "W0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, clsFunc, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 i0.W0(ConfiguredFunction, String) -> TRUE");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_i0_W0", th);
        }

        final String memcPkg = (hookRuntime.type("of.h") != null) ? "of" : "sd";

        // of.h / sd.h
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, memcPkg + ".h", "s", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".h", "p", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".h", "q", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".h", "r", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, memcPkg + ".h", "f", String.class);

        // of.i / sd.i
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".i", "l", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".i", "j", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".i", "k", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, memcPkg + ".i", "e", String.class);
        try {
            Class<?> clsState = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            hookRuntime.hook(memcPkg + ".i", "d", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object objProceed = chain.proceed();
                    if (objProceed instanceof int[]) {
                        int[] iArr = (int[]) objProceed;
                        if (iArr.length >= 3 && iArr[0] > 0 && iArr[1] >= 144) {
                            return objProceed;
                        }
                    }
                    return new int[]{60, 144, 60};
                }
            }, Context.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, clsState);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 " + memcPkg + ".i.d() -> fallback {60, 144, 60}");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_sdi_d", th);
        }

        // of.j / sd.j - OriginOS 7 Strategy V3 full bypass
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, memcPkg + ".j", "l", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".j", "j", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".j", "k", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".j", "h", Integer.TYPE);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".j", "i", Integer.TYPE);
        try {
            Class<?> cfgFuncCls = hookRuntime.type("com.vivo.common.supportlist.pojo.ConfiguredFunction");
            if (cfgFuncCls != null) {
                Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".j", "z", cfgFuncCls, Integer.TYPE);
            }
        } catch (Throwable ignored) {}
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, memcPkg + ".j", "e", String.class);
        try {
            Class<?> clsEntityB = hookRuntime.type("com.vivo.common.frameintersupportlist.entity.b");
            hookRuntime.hook(memcPkg + ".j", "y", clsEntityB, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object objProceed = chain.proceed();
                    if (objProceed != null) {
                        return objProceed;
                    }
                    return injectFrameProfile(hookRuntime, (String) chain.getArg(0));
                }
            }, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 " + memcPkg + ".j.y(String) -> auto-inject frame profile");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_sdj_y", th);
        }

        // of.a & of.h (or sd.a & sd.h) - OriginOS 7 FPS validation & Error suppression
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".a", "n", Integer.TYPE);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".a", "o", Integer.TYPE);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".h", "n", Integer.TYPE);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, memcPkg + ".h", "o", Integer.TYPE);
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, memcPkg + ".a", "w", Context.class);
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, memcPkg + ".d", "w", Context.class);
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "w", Context.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "s0", String.class, String.class);
        Neo10UniversalUnlockHelpers.hookEmptyString(hookRuntime, memcPkg + ".h", "c", Context.class, Integer.TYPE, String.class);
        Neo10UniversalUnlockHelpers.hookEmptyString(hookRuntime, memcPkg + ".h", "i", Context.class, Integer.TYPE, String.class);

        // frameinterpolation.k
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "t", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "u", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "m", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "l", String.class);

        // entity.b.e() safe map guard
        try {
            hookRuntime.hook("com.vivo.common.frameintersupportlist.entity.b", "e", Map.class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        Object res = chain.proceed();
                        if (res instanceof Map && !((Map<?, ?>) res).isEmpty()) {
                            return res;
                        }
                    } catch (Throwable ignored) {}
                    return Neo10UniversalUnlockHelpers.createSafeTipMap();
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked entity.b.e() -> safe tipMap guard");
        } catch (Throwable th) {
            hookRuntime.error("neo10_entity_b_e", th);
        }

        // Defensive hooks on com.vivo.gameassistant.frameinterpolation.k
        XposedInterface.Hooker safe144LabelHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                try {
                    Object res = chain.proceed();
                    if (res != null && !((String) res).isEmpty()) {
                        return res;
                    }
                } catch (Throwable ignored) {}
                return "144 FPS";
            }
        };
        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.k", "p", String.class, safe144LabelHooker, Integer.TYPE, Integer.TYPE);
            hookRuntime.log("[Neo10Unlock] Hooked k.p(int, int) -> safe 144 FPS guard");
        } catch (Throwable th) {
            hookRuntime.error("neo10_k_p", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.k", "e", String.class, safe144LabelHooker, Integer.TYPE, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked k.e(int, String) -> safe 144 FPS guard");
        } catch (Throwable th) {
            hookRuntime.error("neo10_k_e", th);
        }

        for (final String mName : new String[]{"b", "d", "f", "g", "h", "i", "j", "n"}) {
            try {
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.k", mName, String.class, safe144LabelHooker, Integer.TYPE, String.class);
            } catch (Throwable ignored) {}
        }

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            if (stateClass != null) {
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.k", "k", String.class, safe144LabelHooker, stateClass);
            }
        } catch (Throwable ignored) {}

        // frameinterpolation.h
        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "W0", Boolean.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Boolean.FALSE;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked OS7 h.W0() -> FALSE (bypasses monster+ requirement)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_h_W0", th);
        }
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.h", "Q0");
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.h", "U0");
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, "com.vivo.gameassistant.frameinterpolation.h", "S0");
        Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, "com.vivo.gameassistant.frameinterpolation.i", "j", Context.class, String.class);

        // Do NOT block h.w0 or s0.f shutdown calls: blocking them prevents users from turning MEMC off!

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            final Object closeState = stateClass.getField("CLOSE").get(null);
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "z0", Integer.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object state = chain.getArg(0);
                    if (!closeState.equals(state)) {
                        return 144;
                    }
                    return chain.proceed();
                }
            }, stateClass, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 h.z0(state, pkg) -> return 144");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_h_z0", th);
        }

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            final Object closeState = stateClass.getField("CLOSE").get(null);
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "B0", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object state = chain.getArg(0);
                    if (!closeState.equals(state)) {
                        return new int[]{48, 144};
                    }
                    return chain.proceed();
                }
            }, stateClass, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 h.B0(state, pkg) -> return [60, 144]");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_h_B0", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.i", "g", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return new int[]{48, 144};
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked OS7 i.g() -> return [48, 144]");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_i_g", th);
        }

        // IrisUtils s0.b and s0.a (Blue River Toolbox Global MEMC Engine Integration)
        try {
            hookRuntime.hook("com.vivo.common.utils.s0", "b", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Context ctx = (Context) chain.getArg(0);
                    boolean isOpen = ((Boolean) chain.getArg(1)).booleanValue();
                    int pid = ((Integer) chain.getArg(3)).intValue();
                    int[] gameArr = (int[]) chain.getArg(6);
                    Neo10UniversalUnlockState.sIsInterpolationActive = isOpen;
                    if (ctx != null) {
                        Neo10UniversalUnlockState.sCapturedContext = ctx.getApplicationContext();
                    }
                    int realPid = pid > 0 ? pid : Neo10UniversalUnlockState.sLastGamePid;
                    if (realPid < 0) {
                        realPid = 0;
                    }
                    if (realPid > 0) {
                        Neo10UniversalUnlockState.sLastGamePid = realPid;
                    }
                    writeMemcSettings(ctx, isOpen, realPid, false);
                    if (isOpen) {
                        int[] safeGameArr = (gameArr != null && gameArr.length > 0) ? gameArr : new int[]{60};
                        return chain.proceed(new Object[]{ctx, Boolean.TRUE, Integer.valueOf(1), Integer.valueOf(realPid), new int[]{48}, new int[]{144}, safeGameArr});
                    } else {
                        int[] safeGameArr = (gameArr != null && gameArr.length > 0) ? gameArr : new int[]{0};
                        return chain.proceed(new Object[]{ctx, Boolean.FALSE, Integer.valueOf(-1), Integer.valueOf(0), new int[]{0}, new int[]{0}, safeGameArr});
                    }
                }
            }, Context.class, Boolean.TYPE, Integer.TYPE, Integer.TYPE, int[].class, int[].class, int[].class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 s0.b -> Blue River Global MEMC (1:1:0:48:144)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_s0_b", th);
        }

        try {
            hookRuntime.hook("com.vivo.common.utils.s0", "a", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Context ctx = (Context) chain.getArg(0);
                    boolean isOpen = ((Boolean) chain.getArg(1)).booleanValue();
                    int pid = ((Integer) chain.getArg(2)).intValue();
                    Neo10UniversalUnlockState.sIsInterpolationActive = isOpen;
                    if (ctx != null) {
                        Neo10UniversalUnlockState.sCapturedContext = ctx.getApplicationContext();
                    }
                    int realPid = pid > 0 ? pid : Neo10UniversalUnlockState.sLastGamePid;
                    if (realPid < 0) {
                        realPid = 0;
                    }
                    if (realPid > 0) {
                        Neo10UniversalUnlockState.sLastGamePid = realPid;
                    }
                    writeMemcSettings(ctx, isOpen, realPid, true);
                    if (isOpen) {
                        return chain.proceed(new Object[]{ctx, Boolean.TRUE, Integer.valueOf(realPid), Integer.valueOf(48), Integer.valueOf(144), Integer.valueOf(1)});
                    } else {
                        return chain.proceed(new Object[]{ctx, Boolean.FALSE, Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(0), Integer.valueOf(-1)});
                    }
                }
            }, Context.class, Boolean.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 s0.a -> Blue River Global MEMC");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_s0_a", th);
        }
    }

    private static void writeMemcSettings(Context ctx, boolean isOpen, int pid, boolean isSrMode) {
        if (ctx == null) return;
        try {
            ContentResolver cr = ctx.getContentResolver();
            if (isOpen) {
                String val = "1:1:" + pid + ":48:144";
                if (isSrMode) {
                    Settings.System.putString(cr, "gamecube_frame_interpolation_for_sr", val);
                } else {
                    Settings.System.putString(cr, "gamecube_frame_interpolation", val);
                }
                Settings.System.putInt(cr, "nova_memc_status", 1);
                Settings.Global.putString(cr, "game_memc_request_touch_rate", "180");
                Settings.Global.putInt(cr, "memc_main", 1);
            } else {
                if (isSrMode) {
                    Settings.System.putString(cr, "gamecube_frame_interpolation_for_sr", "0:-1:0:0:0");
                } else {
                    Settings.System.putString(cr, "gamecube_frame_interpolation", "0:-1:0:0:0");
                }
                Settings.System.putInt(cr, "nova_memc_status", 0);
                Settings.Global.putString(cr, "game_memc_request_touch_rate", "0");
                Settings.Global.putInt(cr, "memc_main", 0);
            }
        } catch (Throwable ignored) {}
    }

    private static void installOs6Memc(final HookRuntime hookRuntime) {
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.e0", "p0", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.e0", "o0", String.class);

        try {
            Class<?> clsType2 = hookRuntime.type("com.vivo.common.supportlist.pojo.ConfiguredFunction");
            if (clsType2 != null) {
                hookRuntime.hook("com.vivo.gameassistant.utils.e0", "h0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, clsType2, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 e0.h0(ConfiguredFunction, String) -> TRUE");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_e0_h0", th);
        }

        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.h", "s", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.h", "p", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.h", "q", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.h", "r", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "qb.h", "f", String.class);

        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.i", "i", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.i", "g", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.i", "h", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "qb.i", "d", String.class);
        try {
            Class<?> clsType3 = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            hookRuntime.hook("qb.i", "c", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object objProceed = chain.proceed();
                    if (objProceed instanceof int[]) {
                        int[] iArr = (int[]) objProceed;
                        if (iArr.length >= 3 && iArr[0] > 0 && iArr[1] >= 144) {
                            return objProceed;
                        }
                    }
                    return new int[]{60, 144, 60};
                }
            }, Context.class, Integer.TYPE, Integer.TYPE, Integer.TYPE, clsType3);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 qb.i.c() -> fallback {60, 144, 60}");
        } catch (Throwable th) {
            hookRuntime.error("neo10_qbi_c", th);
        }

        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.j", "i", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.j", "g", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qb.j", "h", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "qb.j", "d", String.class);
        try {
            Class<?> clsType4 = hookRuntime.type("com.vivo.common.frameintersupportlist.entity.a");
            hookRuntime.hook("qb.j", "t", clsType4, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object objProceed = chain.proceed();
                    if (objProceed != null) {
                        return objProceed;
                    }
                    return injectFrameProfile(hookRuntime, (String) chain.getArg(0));
                }
            }, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 qb.j.t(String) -> auto-inject frame profile");
        } catch (Throwable th) {
            hookRuntime.error("neo10_qbj_t", th);
        }

        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "t", String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "u", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "m", String.class);
        Neo10UniversalUnlockHelpers.hookSyntheticOaB(hookRuntime, "com.vivo.gameassistant.frameinterpolation.k", "l", String.class);

        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "H0", Boolean.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Boolean.FALSE;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked OS6 h.H0() -> FALSE (bypasses monster+ requirement)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_h_H0", th);
        }
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.h", "C0");
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.frameinterpolation.h", "F0");

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            final Object closeState = stateClass.getField("CLOSE").get(null);
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "p0", Integer.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object state = chain.getArg(0);
                    if (!closeState.equals(state)) {
                        return 144;
                    }
                    return chain.proceed();
                }
            }, stateClass, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 h.p0(state, pkg) -> return 144");
        } catch (Throwable th) {
            hookRuntime.error("neo10_h_p0", th);
        }

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            final Object closeState = stateClass.getField("CLOSE").get(null);
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "r0", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object state = chain.getArg(0);
                    if (!closeState.equals(state)) {
                        return new int[]{60, 144};
                    }
                    return chain.proceed();
                }
            }, stateClass, String.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 h.r0(state, pkg) -> return [60, 144]");
        } catch (Throwable th) {
            hookRuntime.error("neo10_h_r0", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.i", "f", int[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return new int[]{48, 144};
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked OS6 i.f() -> return [48, 144]");
        } catch (Throwable th) {
            hookRuntime.error("neo10_i_f", th);
        }

        try {
            hookRuntime.hook("com.vivo.common.utils.m0", "b", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Context ctx = (Context) chain.getArg(0);
                    boolean ison = (Boolean) chain.getArg(1);
                    int[] depressArr = (int[]) chain.getArg(4);
                    int[] targetArr = (int[]) chain.getArg(5);
                    if (ison) {
                        Neo10UniversalUnlockState.sIsInterpolationActive = true;
                        if (targetArr != null && targetArr.length > 0) {
                            targetArr[0] = 144;
                        }
                        if (depressArr != null && depressArr.length > 0 && depressArr[0] <= 60) {
                            depressArr[0] = 72;
                        }
                        if (ctx != null) {
                            try {
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation_for_sr", "1:1::72:144");
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation", "1:1:0:72:144");
                                Settings.System.putInt(ctx.getContentResolver(), "nova_memc_status", 1);
                                Settings.Global.putInt(ctx.getContentResolver(), "memc_main", 1);
                            } catch (Throwable ignored) {}
                        }
                    } else {
                        Neo10UniversalUnlockState.sIsInterpolationActive = false;
                        if (ctx != null) {
                            try {
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation_for_sr", "0:-1:0:0:0");
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation", "0:0:0:0:0");
                                Settings.System.putInt(ctx.getContentResolver(), "nova_memc_status", 0);
                                Settings.Global.putInt(ctx.getContentResolver(), "memc_main", 0);
                            } catch (Throwable ignored) {}
                        }
                    }
                    return chain.proceed();
                }
            }, Context.class, Boolean.TYPE, Integer.TYPE, Integer.TYPE, int[].class, int[].class, int[].class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 m0.b -> force 144 FPS MEMC");
        } catch (Throwable th) {
            hookRuntime.error("neo10_m0_b", th);
        }

        try {
            hookRuntime.hook("com.vivo.common.utils.m0", "a", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    boolean ison = (Boolean) chain.getArg(1);
                    if (ison) {
                        Neo10UniversalUnlockState.sIsInterpolationActive = true;
                        Context ctx = (Context) chain.getArg(0);
                        int gameIdx = (Integer) chain.getArg(2);
                        int i4 = (Integer) chain.getArg(5);
                        if (ctx != null) {
                            try {
                                String cmd = "1:" + i4 + ":" + gameIdx + ":72:144";
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation_for_sr", cmd);
                                Settings.System.putString(ctx.getContentResolver(), "gamecube_frame_interpolation", cmd);
                                Settings.System.putInt(ctx.getContentResolver(), "nova_memc_status", 1);
                                Settings.Global.putInt(ctx.getContentResolver(), "memc_main", 1);
                            } catch (Throwable ignored) {}
                        }
                        return null;
                    } else {
                        Neo10UniversalUnlockState.sIsInterpolationActive = false;
                    }
                    return chain.proceed();
                }
            }, Context.class, Boolean.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE, Integer.TYPE);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 m0.a -> force 144 FPS SR MEMC");
        } catch (Throwable th) {
            hookRuntime.error("neo10_m0_a", th);
        }

        // Q-Chip section capability gates (OS 6)
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "hd.c", "a", Context.class, String.class);
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "hd.c", "b", Context.class, String.class);
    }

    @SuppressWarnings("unchecked")
    static Object injectFrameProfile(HookRuntime hookRuntime, String str) {
        String str2;
        List list;
        try {
            if (TextUtils.isEmpty(str)) {
                try {
                    Class<?> rCls = hookRuntime.type("com.vivo.gameassistant.r");
                    if (rCls != null) {
                        Object rInst = rCls.getMethod("V", new Class[0]).invoke(null, new Object[0]);
                        str2 = (String) rCls.getMethod("U0", new Class[0]).invoke(rInst, new Object[0]);
                    } else {
                        Class<?> clsType = hookRuntime.type("com.vivo.gameassistant.p");
                        str2 = (String) clsType.getMethod("O0", new Class[0]).invoke(clsType.getMethod("U", new Class[0]).invoke(null, new Object[0]), new Object[0]);
                    }
                } catch (Throwable th) {
                    str2 = str;
                }
            } else {
                str2 = str;
            }
            if (TextUtils.isEmpty(str2)) return null;

            Class<?> serviceClass = hookRuntime.type("com.vivo.gameassistant.AssistantUIService");
            if (serviceClass == null) return null;
            list = (List) serviceClass.getField("h").get(null);
            if (list == null) return null;

            for (Object obj : list) {
                if (obj != null) {
                    try {
                        Method m = obj.getClass().getMethod("o", new Class[0]);
                        if (str2.equals(m.invoke(obj, new Object[0]))) return obj;
                    } catch (Throwable ignored) {
                        try {
                            Method m = obj.getClass().getMethod("l", new Class[0]);
                            if (str2.equals(m.invoke(obj, new Object[0]))) return obj;
                        } catch (Throwable ignored2) {}
                    }
                }
            }

            // OS 7 entity.b
            Class<?> entityBCls = hookRuntime.type("com.vivo.common.frameintersupportlist.entity.b");
            if (entityBCls != null) {
                Class<?> frameItemCls = hookRuntime.type("yb.b");
                if (frameItemCls == null) {
                    frameItemCls = hookRuntime.type("ma.b");
                }
                if (frameItemCls != null) {
                    Constructor<?> ctorItem = frameItemCls.getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE);
                    List<Object> frameList = new ArrayList<>();
                    frameList.add(ctorItem.newInstance(30, 48, 144));
                    frameList.add(ctorItem.newInstance(40, 48, 144));
                    frameList.add(ctorItem.newInstance(45, 48, 144));
                    frameList.add(ctorItem.newInstance(48, 48, 144));
                    frameList.add(ctorItem.newInstance(60, 48, 144));
                    frameList.add(ctorItem.newInstance(60, 60, 120));
                    frameList.add(ctorItem.newInstance(60, 72, 144));
                    frameList.add(ctorItem.newInstance(72, 48, 144));
                    frameList.add(ctorItem.newInstance(90, 48, 144));
                    frameList.add(ctorItem.newInstance(90, 72, 144));
                    frameList.add(ctorItem.newInstance(90, 60, 120));
                    frameList.add(ctorItem.newInstance(120, 48, 144));
                    frameList.add(ctorItem.newInstance(120, 72, 144));
                    frameList.add(ctorItem.newInstance(144, 48, 144));
                    frameList.add(ctorItem.newInstance(144, 72, 144));

                    Neo10UniversalUnlockState.sCurrentGamePkg = str2;
                    int targetGameIndex = 10000;
                    if (str2 != null && (str2.contains("kgvn") || str2.contains("sgame"))) {
                        targetGameIndex = 10;
                    }
                    Constructor<?> ctorEntityB = entityBCls.getConstructor(
                        String.class, String.class, String.class, Integer.TYPE, Boolean.TYPE,
                        List.class, List.class, Map.class, Double.TYPE, Double.TYPE,
                        Integer.TYPE, Integer.TYPE, String.class, Integer.TYPE, Integer.TYPE,
                        Integer.TYPE, String.class
                    );
                    Object newProfile = ctorEntityB.newInstance(
                        str2, str2, "vivo", targetGameIndex, Boolean.FALSE,
                        frameList, frameList, Neo10UniversalUnlockHelpers.createSafeTipMap(), Double.valueOf(48.0d), Double.valueOf(45.0d),
                        60, 144, "1", 1, 1, 1, ""
                    );
                    list.add(newProfile);
                    hookRuntime.log("[Neo10Unlock] Synthesized Frame profile (OS7 144 FPS via " + frameItemCls.getName() + ") for: " + str2);
                    return newProfile;
                }
            }

            // Fallback OS 6 entity.a
            Object objFrame;
            if (!list.isEmpty() && (objFrame = ProfileCopies.frame(list.get(0), str2)) != null) {
                list.add(objFrame);
                hookRuntime.log("[Neo10Unlock] Cloned Frame profile for: " + str2);
                return objFrame;
            }
            Constructor<?> constructor = hookRuntime.type("o9.b").getConstructor(Integer.TYPE, Integer.TYPE, Integer.TYPE);
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            int[] baseFrameratesOs6 = new int[]{30, 40, 45, 48, 50, 60, 72, 90, 120};
            for (int fps : baseFrameratesOs6) {
                int depress = (fps <= 60) ? 72 : fps;
                Object trip = constructor.newInstance(fps, depress, 144);
                arrayList.add(trip);
                arrayList2.add(trip);
            }
            Object objNewInstance3 = hookRuntime.type("com.vivo.common.frameintersupportlist.entity.a").getConstructor(
                String.class, String.class, String.class, Integer.TYPE, Boolean.TYPE, List.class, List.class, Map.class, Double.TYPE, Double.TYPE, Integer.TYPE, Integer.TYPE, String.class
            ).newInstance(str2, str2, "vivo", 0, true, arrayList, arrayList2, Neo10UniversalUnlockHelpers.createSafeTipMap(), Double.valueOf(48.0d), Double.valueOf(45.0d), 1, 0, "");
            list.add(objNewInstance3);
            hookRuntime.log("[Neo10Unlock] Synthesized Frame profile (OS6 144 FPS full-matrix) for: " + str2);
            return objNewInstance3;
        } catch (Throwable th2) {
            hookRuntime.error("injectFrameProfile", th2);
            return null;
        }
    }
}
