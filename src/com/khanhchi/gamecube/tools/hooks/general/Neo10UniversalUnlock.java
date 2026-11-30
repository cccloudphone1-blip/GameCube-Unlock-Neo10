package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;

/**
 * Slim coordinator entrypoint for Neo 10 GameCube unlocks (OS6 + OS7).
 * Delegates feature installation to modular domain classes in this package.
 */
public final class Neo10UniversalUnlock {

    private Neo10UniversalUnlock() {}

    public static void install(final HookRuntime hookRuntime) {
        try {
            boolean isNewOs7 = hookRuntime.type("of.h") != null || hookRuntime.type("nf.a") != null;
            boolean isOs7 = isNewOs7 || hookRuntime.type("sd.h") != null || hookRuntime.type("com.vivo.gameassistant.r") != null;
            hookRuntime.log("[Neo10Unlock] Installing universal unlocks for Neo 10 (Snapdragon 8 Gen 3 - 144 FPS)... Detected OS7=" + isOs7 + ", NewOS7_15_0_07=" + isNewOs7);

            Neo10UniversalUnlockPerf.installCapabilityHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockPerf.installMonsterHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockMemc.installMemcHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockFeatures.installFeatureHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockVsr.installVsrHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockHud.installHudHooks(hookRuntime, isOs7, isNewOs7);
            Neo10UniversalUnlockThermalTouchLed.installThermalHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockThermalTouchLed.installTouchSamplingHooks(hookRuntime, isOs7);
            Neo10UniversalUnlockThermalTouchLed.installCoolLightLedToggle(hookRuntime, isOs7);

            hookRuntime.log("[Neo10Unlock] ALL NEO 10 HOOKS INSTALLED SUCCESSFULLY! (Dual-Engine OS6 + OS7 Active)");
        } catch (Throwable th) {
            hookRuntime.error("Neo10UniversalUnlock_install", th);
        }
    }

    public static Context getLiveContext(HookRuntime r) {
        return Neo10UniversalUnlockState.getLiveContext(r);
    }

    public static void applyPerformanceMode(HookRuntime r, boolean enableMonster) {
        Neo10UniversalUnlockPerf.applyPerformanceMode(r, enableMonster);
    }

    public static void onModeChanged(HookRuntime r, Object modeObj) {
        Neo10UniversalUnlockPerf.onModeChanged(r, modeObj);
    }

    public static void onBooleanChanged(HookRuntime r, boolean enabled) {
        Neo10UniversalUnlockPerf.onBooleanChanged(r, enabled);
    }

    public static void acquireMonsterLock(HookRuntime r) {
        Neo10UniversalUnlockPerf.acquireMonsterLock(r);
    }

    public static void releaseMonsterLock(HookRuntime r) {
        Neo10UniversalUnlockPerf.releaseMonsterLock(r);
    }

    public static void pauseMonsterHardwareLockOnExit(HookRuntime r) {
        Neo10UniversalUnlockPerf.pauseMonsterHardwareLockOnExit(r);
    }

    public static boolean isSmallWindowApp(String forePkg, Context ctx) {
        return Neo10UniversalUnlockState.isSmallWindowApp(forePkg, ctx);
    }

    public static boolean isLauncher(String forePkg) {
        return Neo10UniversalUnlockState.isLauncher(forePkg);
    }

    public static boolean isSmallWindowActive(Context ctx) {
        return Neo10UniversalUnlockState.isSmallWindowActive(ctx);
    }

    public static void forceCleanUpInterpolation(Context ctx, int pid) {
        Neo10UniversalUnlockState.forceCleanUpInterpolation(ctx, pid);
    }
}
