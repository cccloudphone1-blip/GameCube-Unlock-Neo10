package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import io.github.libxposed.api.XposedInterface;

/**
 * Esports / Competition Mode & GameCube 15.0 Full Feature Unlock Suite (excl. Macro).
 * Preserves GAME_WATCH_HOOK -> FALSE so OFFSCREEN_AUTO_PLAY stays active.
 */
final class Neo10UniversalUnlockFeatures {

    private Neo10UniversalUnlockFeatures() {}

    static void installFeatureHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (!isOs7) return;

        try {
            Class<?> clsFunc = hookRuntime.type("com.vivo.common.supportlist.pojo.ConfiguredFunction");
            if (clsFunc != null) {
                hookRuntime.hook("com.vivo.gameassistant.utils.i0", "p0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        Object func = chain.getArg(0);
                        if (func != null && "GAME_WATCH_HOOK".equals(func.toString())) {
                            return Boolean.FALSE; // DO NOT bypass, ensures OFFSCREEN_AUTO_PLAY appears!
                        }
                        return Boolean.TRUE;
                    }
                }, clsFunc, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 i0.p0(ConfiguredFunction, String) -> TRUE (except GAME_WATCH_HOOK -> FALSE for OFFSCREEN_AUTO_PLAY)");

                hookRuntime.hook("com.vivo.gameassistant.utils.i0", "q0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, clsFunc);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 i0.q0(ConfiguredFunction) -> TRUE (Model Capability)");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_i0_competition_mode", th);
        }

        try {
            Class<?> clsSwitchType = hookRuntime.type("com.vivo.gameassistant.homegui.sideslide.controlcenter.switches.model.QuickSwitchItemType");
            if (clsSwitchType != null) {
                hookRuntime.hook("com.vivo.gameassistant.utils.i0", "X0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, clsSwitchType, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 i0.X0(QuickSwitchItemType, String) -> TRUE");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_i0_X0", th);
        }

        try {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.electronic.a", "e");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.electronic.a", "d");
            hookRuntime.log("[Neo10Unlock] Hooked OS7 electronic.a (e, d) -> TRUE (Esports Mode Sidebar Enabler)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_electronic_a", th);
        }

        try {
            // 1. GAME_4D_SHOCK
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "Z0", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "j1", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "R1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "g2", Context.class);

            // 2. GAME_CHRONOMETER & COUNT_DOWN
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "d1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysFalse(hookRuntime, "com.vivo.common.a", "o2");

            // 3. BACK_RECORD & DEATH_REPLAY
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "a1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "b1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "m1");

            // 4. GAME_CUSTOM_SOUND & SUPER_AUDIO
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "W0", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "P1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "n");

            // 5. GAME_DISPLAY_RATIO (21:9)
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "qg.l", "b", Context.class, String.class);

            // 6. HAWK_EYE & VISUAL_ENHANCEMENT
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "i1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "A1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "L1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "p1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "y0");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "X0");

            // 7. VOICE_CHANGER
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "G0", Context.class);

            // 8. NETWORK_ENHANCEMENT
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.g", "i");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "k0");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "w1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "x1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "r0");

            // 9. GAME_DIRECT_CHARGE
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "I0");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "h1");

            // 10. GAME_ANALYSIS, GESTURE_CONTROL & GAME_ASSISTANT
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.utils.i0", "e1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.m", "y1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.m", "q1", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.m", "y2", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.m", "N2", Context.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.utils.m", "E2", Context.class);

            // 11. AI_LIBRARY & VOICE_HIGHLIGHT
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "H1");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "re.d", "r", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.a", "i2");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "tk.b", "Z");

            hookRuntime.log("[Neo10Unlock] ALL REMAINING GAMECUBE 15.0 FEATURES HOOKED SUCCESSFULLY (Build 40)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_full_feature_suite", th);
        }
    }
}
