package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import android.text.SpannableStringBuilder;
import android.widget.TextView;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;

/**
 * FPS HUD Interpolation Display hooks (PhoneStatusPanelLayout, nf/rd, framedisplay) & Q-Chip 144 FPS descriptions.
 */
final class Neo10UniversalUnlockHud {

    private Neo10UniversalUnlockHud() {}

    static void installHudHooks(final HookRuntime hookRuntime, final boolean isOs7, final boolean isNewOs7) {
        if (isOs7) {
            installOs7Hud(hookRuntime, isNewOs7);
        } else {
            installOs6Hud(hookRuntime);
        }
        installQChipDescriptionHooks(hookRuntime, isOs7);
    }

    private static TextView findPanelField(Object panel, String primary, String fallback) throws Exception {
        try {
            Field f = panel.getClass().getDeclaredField(primary);
            f.setAccessible(true);
            return (TextView) f.get(panel);
        } catch (NoSuchFieldException ignored) {
            Field f = panel.getClass().getDeclaredField(fallback);
            f.setAccessible(true);
            return (TextView) f.get(panel);
        }
    }

    private static void installOs7Hud(final HookRuntime hookRuntime, boolean isNewOs7) {
        try {
            XposedInterface.Hooker panelUpdateHooker = new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object panel = chain.getThisObject();
                        Field ctxField = panel.getClass().getDeclaredField("y");
                        ctxField.setAccessible(true);
                        Context ctx = (Context) ctxField.get(panel);

                        TextView tvLabel = findPanelField(panel, "g0", "O");
                        TextView tvValue = findPanelField(panel, "f0", "N");

                        if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, ctx)) {
                            if (tvLabel != null) {
                                tvLabel.setText("FPS nội suy");
                            }
                            if (tvValue != null) {
                                tvValue.setText("144");
                            }
                        } else {
                            if (tvLabel != null) {
                                tvLabel.setText("FPS");
                            }
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            };
            String panelMethod = isNewOs7 ? "k" : "o";
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.controlcenter.statuspanel.PhoneStatusPanelLayout", panelMethod, Void.TYPE, panelUpdateHooker, SpannableStringBuilder.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 PhoneStatusPanelLayout." + panelMethod + " -> update FPS HUD");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_panel_update", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.controlcenter.statuspanel.PhoneStatusPanelLayout", "A0", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object panel = chain.getThisObject();
                        Context ctx = (Context) chain.getArg(0);
                        TextView tvLabel = findPanelField(panel, "g0", "O");
                        if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, ctx) && tvLabel != null) {
                            tvLabel.setText("FPS nội suy");
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            }, Context.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS7 PhoneStatusPanelLayout.A0 -> init FPS HUD label");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_panel_A0", th);
        }

        final String hudPkg = (hookRuntime.type("nf.a") != null) ? "nf" : "rd";
        final int frameInterFpsId = "nf".equals(hudPkg) ? 2131821278 : 2131821255;

        XposedInterface.Hooker hudResIdHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, null)) {
                    return frameInterFpsId;
                }
                return chain.proceed();
            }
        };
        XposedInterface.Hooker hudFloatHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, null)) {
                    return Float.valueOf(144.0f);
                }
                return chain.proceed();
            }
        };
        XposedInterface.Hooker hudTextHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, null)) {
                    return new SpannableStringBuilder("144");
                }
                return chain.proceed();
            }
        };
        XposedInterface.Hooker hudBoolHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.shouldForce144Hud(hookRuntime, null)) {
                    return Boolean.TRUE;
                }
                return chain.proceed();
            }
        };

        try {
            hookRuntime.hook(hudPkg + ".a", "a", Integer.TYPE, hudResIdHooker);
            hookRuntime.hook(hudPkg + ".a", "b", SpannableStringBuilder.class, hudTextHooker, Integer.TYPE);
            if ("nf".equals(hudPkg)) {
                hookRuntime.hook("nf.a", "e", Float.TYPE, hudFloatHooker, Boolean.TYPE);
                hookRuntime.hook("nf.a", "f", Float.class, hudFloatHooker, Boolean.TYPE);
                hookRuntime.hook("nf.a", "g", Boolean.TYPE, hudBoolHooker);
            } else {
                hookRuntime.hook("rd.a", "e", Float.class, hudFloatHooker, Boolean.TYPE);
                hookRuntime.hook("rd.a", "f", Boolean.TYPE, hudBoolHooker);
            }
            hookRuntime.log("[Neo10Unlock] Hooked OS7 " + hudPkg + ".a -> FPS strategy interpolation hooks");
        } catch (Throwable th) {
            hookRuntime.error("neo10_os7_huda_hooks", th);
        }

        String[] subStrategies = "nf".equals(hudPkg) ? new String[]{"c", "d", "e", "g"} : new String[]{"c", "d", "g"};
        for (String sub : subStrategies) {
            try {
                String clsName = hudPkg + "." + sub;
                hookRuntime.hook(clsName, "a", Integer.TYPE, hudResIdHooker);
                hookRuntime.hook(clsName, "f", Float.class, hudFloatHooker, Boolean.TYPE);
                hookRuntime.hook(clsName, "b", SpannableStringBuilder.class, hudTextHooker, Integer.TYPE);
                if ("nf".equals(hudPkg)) {
                    hookRuntime.hook(clsName, "g", Boolean.TYPE, hudBoolHooker);
                }
            } catch (Throwable ignored) {}
        }
        hookRuntime.log("[Neo10Unlock] Hooked OS7 " + hudPkg + ".c/d/e/g -> Q2 strategy interpolation hooks");
    }

    private static void installOs6Hud(final HookRuntime hookRuntime) {
        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.controlcenter.statuspanel.PhoneStatusPanelLayout", "q", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object panel = chain.getThisObject();
                        Field ctxField = panel.getClass().getDeclaredField("y");
                        ctxField.setAccessible(true);
                        Context ctx = (Context) ctxField.get(panel);

                        Field nField = panel.getClass().getDeclaredField("N");
                        nField.setAccessible(true);
                        TextView tvLabel = (TextView) nField.get(panel);

                        Field mField = panel.getClass().getDeclaredField("M");
                        mField.setAccessible(true);
                        TextView tvValue = (TextView) mField.get(panel);

                        if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, ctx)) {
                            if (tvLabel != null) tvLabel.setText("FPS nội suy");
                            if (tvValue != null) tvValue.setText("144");
                        } else {
                            if (tvLabel != null) tvLabel.setText("FPS");
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            }, SpannableStringBuilder.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 PhoneStatusPanelLayout.q -> update FPS HUD");
        } catch (Throwable th) {
            hookRuntime.error("neo10_panel_q", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.controlcenter.statuspanel.PhoneStatusPanelLayout", "t0", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object panel = chain.getThisObject();
                        Context ctx = (Context) chain.getArg(0);
                        Field nField = panel.getClass().getDeclaredField("N");
                        nField.setAccessible(true);
                        TextView tvLabel = (TextView) nField.get(panel);
                        if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, ctx) && tvLabel != null) {
                            tvLabel.setText("FPS nội suy");
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            }, Context.class);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 PhoneStatusPanelLayout.t0 -> init FPS HUD label");
        } catch (Throwable th) {
            hookRuntime.error("neo10_panel_t0", th);
        }

        XposedInterface.Hooker os6IdHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, null)) return 2131821255;
                return chain.proceed();
            }
        };
        XposedInterface.Hooker os6FloatHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, null)) return Float.valueOf(144.0f);
                return chain.proceed();
            }
        };
        XposedInterface.Hooker os6TextHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, null)) return new SpannableStringBuilder("144");
                return chain.proceed();
            }
        };
        XposedInterface.Hooker os6BoolHooker = new XposedInterface.Hooker() {
            public Object intercept(XposedInterface.Chain chain) throws Throwable {
                if (Neo10UniversalUnlockState.isMemcActive(hookRuntime, null)) return Boolean.TRUE;
                return chain.proceed();
            }
        };

        try {
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.a", "a", Integer.TYPE, os6IdHooker);
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.a", "f", Float.class, os6FloatHooker, Boolean.TYPE);
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.a", "b", SpannableStringBuilder.class, os6TextHooker, Integer.TYPE);
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.a", "g", Boolean.TYPE, os6BoolHooker);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 framedisplay.a -> FPS strategy interpolation hooks");
        } catch (Throwable th) {
            hookRuntime.error("neo10_fda_hooks", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.b", "a", Integer.TYPE, os6IdHooker);
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.b", "f", Float.class, os6FloatHooker, Boolean.TYPE);
            hookRuntime.hook("com.vivo.gameassistant.framedisplay.b", "b", SpannableStringBuilder.class, os6TextHooker, Integer.TYPE);
            hookRuntime.log("[Neo10Unlock] Hooked OS6 framedisplay.b -> Q2 strategy interpolation hooks");
        } catch (Throwable th) {
            hookRuntime.error("neo10_fdb_hooks", th);
        }
    }

    private static void installQChipDescriptionHooks(final HookRuntime hookRuntime, final boolean isOs7) {
        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.qchip.QSuperFrameView", "onAttachedToWindow", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object res = chain.proceed();
                    try {
                        Object view = chain.getThisObject();
                        String fieldName = isOs7 ? "o" : "n";
                        Field nField = view.getClass().getDeclaredField(fieldName);
                        nField.setAccessible(true);
                        TextView tvBottom = (TextView) nField.get(view);
                        if (tvBottom != null) {
                            tvBottom.setText("Nội suy tối đa 144 FPS siêu mượt từ mọi khung hình gốc bằng chip hiển thị độc lập Q-Chip");
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked QSuperFrameView.onAttachedToWindow -> force 144 FPS description");
        } catch (Throwable th) {
            hookRuntime.error("neo10_qsuperframe_desc", th);
        }

        try {
            Class<?> stateClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.FrameInterpolationState");
            if (stateClass != null) {
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.frameinterstrategy.FrameInterViewV3", "setBottomTip", Void.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        Object res = chain.proceed();
                        try {
                            Object view = chain.getThisObject();
                            Field uField = view.getClass().getDeclaredField("u");
                            Field tField = view.getClass().getDeclaredField("t");
                            uField.setAccessible(true);
                            tField.setAccessible(true);
                            TextView tvU = (TextView) uField.get(view);
                            TextView tvT = (TextView) tField.get(view);
                            String desc = "Nội suy tối đa 144 FPS siêu mượt từ mọi khung hình gốc bằng chip hiển thị độc lập Q-Chip";
                            if (tvU != null && tvU.getVisibility() == 0) tvU.setText(desc);
                            if (tvT != null && tvT.getVisibility() == 0) tvT.setText(desc);
                        } catch (Throwable ignored) {}
                        return res;
                    }
                }, stateClass);
                hookRuntime.log("[Neo10Unlock] Hooked FrameInterViewV3.setBottomTip -> force 144 FPS description");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_frameinterv3_tip", th);
        }
    }
}
