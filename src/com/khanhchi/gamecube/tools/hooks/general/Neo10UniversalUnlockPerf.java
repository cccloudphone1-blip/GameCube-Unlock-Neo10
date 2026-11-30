package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import android.provider.Settings;
import android.view.View;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * Hardware capability unlocks + Monster+ mode hooks & Snapdragon 8 Gen 3 perfLock lease.
 */
final class Neo10UniversalUnlockPerf {

    private static volatile int monsterLockHandle = -1;
    private static volatile Object vperfInstance = null;
    private static volatile Object boostFrameworkInstance = null;
    private static volatile boolean isMonsterActive = false;
    private static ScheduledExecutorService sWatchdogExecutor = null;

    // Verified stable Qualcomm Snapdragon 8 Gen 3 (SM8650) Monster+ Boost Opcodes (Build 16 Base)
    private static final int[] SM8650_MONSTER_OPCODES = new int[]{
        1086324736, 2,       // 0x40c00000: Sched Boost Level 2
        1115701248, 0,       // 0x42804000: GPU Min Power Level 0 (Adreno 750 max freq 903MHz)
        1115717632, 0,       // 0x42808000: GPU DCVS Bus Max
        1098907648, 0,       // 0x41800000: DDR Bandwidth / Cores online
        1082130688, 2265,    // 0x40800100: Cluster 1 Min Freq (2265 MHz)
        1082130432, 2956,    // 0x40800000: Cluster 0 Min Freq (2956 MHz)
        1082130944, 3148,    // 0x40800200: Cluster 2 Min Freq (3148 MHz)
        1082131200, 3302,    // 0x40800300: Cluster 3 Min Freq (3302 MHz - Cortex-X4 Prime Core!)
        1082146816, 4095,    // 0x40804000: Cluster 0 Max Freq 4095
        1082147072, 4095,    // 0x40804100: Cluster 1 Max Freq 4095
        1082147328, 4095,    // 0x40804200: Cluster 2 Max Freq 4095
        1082147584, 4095,    // 0x40804300: Cluster 3 Max Freq 4095
        -267386880, 100      // 0xf0100000: Power Policy 100% Performance Mode
    };

    private Neo10UniversalUnlockPerf() {}

    static synchronized void applyPerformanceMode(final HookRuntime r, final boolean enableMonster) {
        try {
            if (enableMonster) {
                acquireMonsterLock(r);
            } else {
                releaseMonsterLock(r);
            }
        } catch (Throwable t) {
            r.error("applyPerformanceMode", t);
        }
    }

    static void onModeChanged(final HookRuntime r, final Object modeObj) {
        if (modeObj == null) return;
        try {
            String modeName = modeObj.toString().toUpperCase();
            if (modeName.contains("MONSTER") || modeName.contains("PLUS") || modeName.contains("COOLER") || modeName.contains("BOOST") || modeName.contains("ENHANCED")) {
                acquireMonsterLock(r);
            } else if (modeName.contains("NORMAL") || modeName.contains("BALANCE") || modeName.contains("POWER") || modeName.contains("SAVING") || modeName.contains("BATTERY")) {
                releaseMonsterLock(r);
            }
        } catch (Throwable ignored) {}
    }

    static void onBooleanChanged(final HookRuntime r, final boolean enabled) {
        if (enabled) {
            acquireMonsterLock(r);
        } else {
            releaseMonsterLock(r);
        }
    }

    private static synchronized void startWatchdogLease(final HookRuntime r) {
        if (sWatchdogExecutor != null && !sWatchdogExecutor.isShutdown()) return;
        sWatchdogExecutor = Executors.newSingleThreadScheduledExecutor();
        sWatchdogExecutor.scheduleAtFixedRate(new Runnable() {
            @Override
            public void run() {
                if (isMonsterActive) {
                    try {
                        Object vperf = getVPerf(r);
                        if (vperf != null) {
                            Method acq = vperf.getClass().getMethod("perfLockAcquire", Integer.TYPE, int[].class);
                            Object res = acq.invoke(vperf, 0, SM8650_MONSTER_OPCODES);
                            if (res instanceof Integer && ((Integer) res) > 0) {
                                monsterLockHandle = (Integer) res;
                            }
                            return;
                        }
                        Object bf = getBoostFramework(r);
                        if (bf != null) {
                            Method acq = bf.getClass().getMethod("perfLockAcquire", Integer.TYPE, int[].class);
                            Object res = acq.invoke(bf, 0, SM8650_MONSTER_OPCODES);
                            if (res instanceof Integer && ((Integer) res) > 0) {
                                monsterLockHandle = (Integer) res;
                            }
                        }
                    } catch (Throwable ignored) {}
                }
            }
        }, 3, 3, TimeUnit.SECONDS);
    }

    private static synchronized void stopWatchdogLease() {
        if (sWatchdogExecutor != null) {
            try {
                sWatchdogExecutor.shutdownNow();
            } catch (Throwable ignored) {}
            sWatchdogExecutor = null;
        }
    }

    private static synchronized Object getVPerf(HookRuntime r) {
        if (vperfInstance != null) return vperfInstance;
        try {
            Context ctx = Neo10UniversalUnlockState.getAssistantContext(r);
            Class<?> vperfClass = r.type("com.vivo.framework.vperf.VivoPerfManager");
            if (vperfClass == null) {
                try {
                    vperfClass = Class.forName("com.vivo.framework.vperf.VivoPerfManager");
                } catch (Throwable ignored) {}
            }
            if (vperfClass != null) {
                if (ctx != null) {
                    try {
                        Method getInstanceMethod = vperfClass.getMethod("getInstance", Context.class);
                        vperfInstance = getInstanceMethod.invoke(null, ctx);
                    } catch (Throwable ignored) {}
                    if (vperfInstance == null) {
                        try {
                            Constructor<?> ctor = vperfClass.getDeclaredConstructor(Context.class);
                            ctor.setAccessible(true);
                            vperfInstance = ctor.newInstance(ctx);
                        } catch (Throwable ignored) {}
                    }
                }
                if (vperfInstance == null) {
                    try {
                        Constructor<?> ctor = vperfClass.getDeclaredConstructor();
                        ctor.setAccessible(true);
                        vperfInstance = ctor.newInstance();
                    } catch (Throwable ignored) {}
                }
            }
        } catch (Throwable t) {
            r.error("getVPerf", t);
        }
        return vperfInstance;
    }

    private static synchronized Object getBoostFramework(HookRuntime r) {
        if (boostFrameworkInstance != null) return boostFrameworkInstance;
        try {
            Class<?> bfClass = r.type("android.util.BoostFramework");
            if (bfClass == null) {
                try {
                    bfClass = Class.forName("android.util.BoostFramework");
                } catch (Throwable ignored) {}
            }
            if (bfClass != null) {
                Constructor<?> ctor = bfClass.getDeclaredConstructor();
                ctor.setAccessible(true);
                boostFrameworkInstance = ctor.newInstance();
            }
        } catch (Throwable ignored) {}
        return boostFrameworkInstance;
    }

    static synchronized void acquireMonsterLock(final HookRuntime r) {
        try {
            if (isMonsterActive && monsterLockHandle > 0) return;
            isMonsterActive = true;
            r.log("[Neo10Unlock] >>> ACTIVATING MONSTER+ FULL OVERCLOCK (CPU+GPU MAX) <<<");

            Context ctx = Neo10UniversalUnlockState.getLiveContext(r);
            if (ctx != null) {
                try {
                    Settings.System.putInt(ctx.getContentResolver(), "game_plus_mode_key", 1);
                    Settings.System.putInt(ctx.getContentResolver(), "vivo_game_high_perf_enable", 1);
                } catch (Throwable ignored) {}
            }

            Object vperf = getVPerf(r);
            if (vperf != null) {
                try {
                    Method acq = vperf.getClass().getMethod("perfLockAcquire", Integer.TYPE, int[].class);
                    Object res = acq.invoke(vperf, 0, SM8650_MONSTER_OPCODES);
                    if (res instanceof Integer && ((Integer) res) > 0) {
                        monsterLockHandle = (Integer) res;
                        r.log("[Neo10Unlock] >>> Monster+ SNAPDRAGON 8 GEN 3 OVERCLOCK ACQUIRED via VivoPerf (handle=" + monsterLockHandle + ") <<<");
                        startWatchdogLease(r);
                        return;
                    }
                } catch (Throwable t) {
                    r.error("vperf_acq", t);
                }
            }

            Object bf = getBoostFramework(r);
            if (bf != null) {
                try {
                    Method acq = bf.getClass().getMethod("perfLockAcquire", Integer.TYPE, int[].class);
                    Object res = acq.invoke(bf, 0, SM8650_MONSTER_OPCODES);
                    if (res instanceof Integer && ((Integer) res) > 0) {
                        monsterLockHandle = (Integer) res;
                        r.log("[Neo10Unlock] >>> Monster+ SNAPDRAGON 8 GEN 3 OVERCLOCK ACQUIRED via BoostFramework (handle=" + monsterLockHandle + ") <<<");
                        startWatchdogLease(r);
                        return;
                    }
                } catch (Throwable t) {
                    r.error("bf_acq", t);
                }
            }
            startWatchdogLease(r);
        } catch (Throwable t) {
            r.error("acquireMonsterLock", t);
        }
    }

    private static void releasePerfHandle(HookRuntime r, int handle) {
        Object vperf = getVPerf(r);
        if (vperf != null) {
            try {
                Method relHandler = vperf.getClass().getMethod("perfLockReleaseHandler", Integer.TYPE);
                relHandler.invoke(vperf, handle);
            } catch (Throwable ignored) {}
            try {
                Method rel = vperf.getClass().getMethod("perfLockRelease");
                rel.invoke(vperf);
            } catch (Throwable ignored) {}
        }

        Object bf = getBoostFramework(r);
        if (bf != null) {
            try {
                Method relHandler = bf.getClass().getMethod("perfLockReleaseHandler", Integer.TYPE);
                relHandler.invoke(bf, handle);
            } catch (Throwable ignored) {}
            try {
                Method rel = bf.getClass().getMethod("perfLockRelease");
                rel.invoke(bf);
            } catch (Throwable ignored) {}
        }
    }

    static synchronized void releaseMonsterLock(final HookRuntime r) {
        try {
            isMonsterActive = false;
            stopWatchdogLease();
            r.log("[Neo10Unlock] >>> RESTORING NORMAL / BALANCE MODE <<<");

            Context ctx = Neo10UniversalUnlockState.getLiveContext(r);
            if (ctx != null) {
                try {
                    Settings.System.putInt(ctx.getContentResolver(), "game_plus_mode_key", 0);
                    Settings.System.putInt(ctx.getContentResolver(), "vivo_game_high_perf_enable", 0);
                } catch (Throwable ignored) {}
            }

            if (monsterLockHandle > 0) {
                int handle = monsterLockHandle;
                monsterLockHandle = -1;
                releasePerfHandle(r, handle);
                r.log("[Neo10Unlock] >>> Monster+ Overclock RELEASED (handle=" + handle + ") -> RESTORED TO BALANCED <<<");
            }
        } catch (Throwable t) {
            r.error("releaseMonsterLock", t);
        } finally {
            monsterLockHandle = -1;
            isMonsterActive = false;
        }
    }

    static synchronized void pauseMonsterHardwareLockOnExit(final HookRuntime r) {
        try {
            isMonsterActive = false;
            stopWatchdogLease();
            if (monsterLockHandle > 0) {
                int handle = monsterLockHandle;
                monsterLockHandle = -1;
                releasePerfHandle(r, handle);
                r.log("[Neo10Unlock] >>> Game exited: Paused Monster+ hardware lock & stopped watchdog (Zero-Drain Idle) <<<");
            }
        } catch (Throwable ignored) {
        } finally {
            monsterLockHandle = -1;
            isMonsterActive = false;
        }
    }

    static void installCapabilityHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (isOs7) {
            for (String m : new String[]{"o1", "S0", "m1", "Z1", "u0", "M0", "v1", "I1", "z0", "J1", "d0", "V", "a2", "b2"}) {
                Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", m);
            }
            try {
                hookRuntime.hook("com.vivo.common.a", "I", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked OS7 com.vivo.common.a.I() -> 2 (HIGH)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_common_a_I", th);
            }
        } else {
            for (String m : new String[]{"Y0", "W0", "H1", "k0", "z0", "f1", "q1", "o0", "r1", "V", "O", "I1"}) {
                Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", m);
            }
            try {
                hookRuntime.hook("com.vivo.common.a", "C", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked OS6 com.vivo.common.a.C() -> 2 (HIGH)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_common_a_C", th);
            }
        }
    }

    static void installMonsterHooks(final HookRuntime hookRuntime, boolean isOs7) {
        Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.a", "a");
        try {
            Class<?> clsType = hookRuntime.type("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeType");
            if (clsType != null) {
                final Object obj = clsType.getField("MONSTER_PLUS").get(null);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.a", "e", clsType, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return obj;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked a.e() -> ModeType.MONSTER_PLUS");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_modeshift_a_e", th);
        }

        Class<?> modeTypeClass = hookRuntime.type("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeType");

        if (isOs7) {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.o", "m");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.o", "n");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.o", "o");

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "f0", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return chain.proceed(new Object[]{Boolean.TRUE});
                    }
                }, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked ModeShiftBar.f0(boolean) -> force true");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_bar_f0", th);
            }

            try {
                if (modeTypeClass != null) {
                    XposedInterface.Hooker modeBarHooker = new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    };
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "Z", Void.TYPE, modeBarHooker, modeTypeClass, Boolean.TYPE);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "a0", Void.TYPE, modeBarHooker, modeTypeClass, Boolean.TYPE);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "c0", Void.TYPE, modeBarHooker, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS7 ModeShiftBar.Z, a0, c0 -> dynamic overclock");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_bar_Z_c0", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "K", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        try {
                            Object arg0 = chain.getArg(0);
                            if (arg0 instanceof Boolean) {
                                onBooleanChanged(hookRuntime, ((Boolean) arg0).booleanValue());
                            }
                        } catch (Throwable ignored) {}
                        return chain.proceed();
                    }
                }, Boolean.TYPE, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 ModeShiftBar.K(boolean, boolean)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_bar_K", th);
            }

            try {
                if (modeTypeClass != null) {
                    XposedInterface.Hooker modePresenterHooker = new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    };
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.q", "h", Void.TYPE, modePresenterHooker, modeTypeClass);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.m", "x0", Void.TYPE, modePresenterHooker, modeTypeClass);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.m", "C0", Void.TYPE, modePresenterHooker, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS7 presenter q.h & m.x0 & m.C0 -> dynamic overclock");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_presenter_hooks", th);
            }

            try {
                if (modeTypeClass != null) {
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.o", "w", Void.TYPE, new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    }, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS7 modeshift.o.w(ModeType)");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_modeshift_o_w", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.o", "v", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        try {
                            Object arg = chain.getArg(0);
                            if (arg instanceof Boolean) {
                                onBooleanChanged(hookRuntime, ((Boolean) arg).booleanValue());
                            }
                        } catch (Throwable ignored) {}
                        return chain.proceed();
                    }
                }, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 modeshift.o.v(boolean)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_modeshift_o_v", th);
            }
        } else {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.n", "m");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.n", "n");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.n", "o");

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "J", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return chain.proceed(new Object[]{Boolean.TRUE});
                    }
                }, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 ModeShiftBar.J(boolean) -> force true");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_bar_J", th);
            }

            try {
                if (modeTypeClass != null) {
                    XposedInterface.Hooker modeBarHooker = new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    };
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "F", Void.TYPE, modeBarHooker, modeTypeClass, Boolean.TYPE);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "G", Void.TYPE, modeBarHooker, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS6 ModeShiftBar.F & G -> dynamic overclock");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_bar_F_G", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "v", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        try {
                            Object arg0 = chain.getArg(0);
                            if (arg0 instanceof Boolean) {
                                onBooleanChanged(hookRuntime, ((Boolean) arg0).booleanValue());
                            }
                        } catch (Throwable ignored) {}
                        return chain.proceed();
                    }
                }, Boolean.TYPE, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 ModeShiftBar.v(boolean, boolean)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_bar_v", th);
            }

            try {
                if (modeTypeClass != null) {
                    XposedInterface.Hooker modePresenterHooker = new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    };
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.p", "h", Void.TYPE, modePresenterHooker, modeTypeClass);
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.l", "x0", Void.TYPE, modePresenterHooker, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS6 presenter p.h & l.x0 -> dynamic overclock");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_presenter_hooks", th);
            }

            try {
                if (modeTypeClass != null) {
                    hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.n", "w", Void.TYPE, new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            try {
                                onModeChanged(hookRuntime, chain.getArg(0));
                            } catch (Throwable ignored) {}
                            return chain.proceed();
                        }
                    }, modeTypeClass);
                    hookRuntime.log("[Neo10Unlock] Hooked OS6 modeshift.n.w(ModeType)");
                }
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_modeshift_n_w", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.n", "v", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        try {
                            Object arg = chain.getArg(0);
                            if (arg instanceof Boolean) {
                                onBooleanChanged(hookRuntime, ((Boolean) arg).booleanValue());
                            }
                        } catch (Throwable ignored) {}
                        return chain.proceed();
                    }
                }, Boolean.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 modeshift.n.v(boolean)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os6_modeshift_n_v", th);
            }
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.modeshift.ModeShiftBar", "onAttachedToWindow", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object viewObj = chain.getThisObject();
                        if (viewObj instanceof View) {
                            Neo10UniversalUnlockState.sCapturedContext = ((View) viewObj).getContext();
                            int plusVal = Settings.System.getInt(Neo10UniversalUnlockState.sCapturedContext.getContentResolver(), "game_plus_mode_key", 0);
                            if (plusVal == 1) {
                                acquireMonsterLock(hookRuntime);
                            }
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked ModeShiftBar.onAttachedToWindow -> context capture");
        } catch (Throwable th) {
            hookRuntime.error("neo10_bar_attach", th);
        }
    }
}
