package com.khanhchi.gamecube.tools.hooks.general;

import android.content.ContentResolver;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.List;

/**
 * Shared runtime state, Context resolution, HUD 144 toggle, small-window checks, and MEMC cleanup.
 */
final class Neo10UniversalUnlockState {

    static final String KEY_FORCE_144_HUD_DISPLAY = "neo10_force_144_hud_display";

    static volatile boolean sIsInterpolationActive = false;
    static volatile Context sCapturedContext = null;
    static volatile String sCurrentGamePkg = null;
    static volatile int sLastGamePid = -1;
    static volatile String sCurrentForePkg = null;

    private Neo10UniversalUnlockState() {}

    static Context getLiveContext(HookRuntime r) {
        if (sCapturedContext != null) return sCapturedContext;
        return getAssistantContext(r);
    }

    static Context getAssistantContext(HookRuntime r) {
        try {
            Class<?> serviceClass = r.type("com.vivo.gameassistant.AssistantUIService");
            if (serviceClass != null) {
                Field fField = serviceClass.getField("f");
                return (Context) fField.get(null);
            }
        } catch (Throwable ignored) {}
        return null;
    }

    static boolean isMemcActive(HookRuntime r, Context ctx) {
        if (sIsInterpolationActive) return true;
        if (ctx == null && r != null) {
            ctx = getAssistantContext(r);
        }
        if (ctx != null) {
            try {
                String val1 = Settings.System.getString(ctx.getContentResolver(), "gamecube_frame_interpolation_for_sr");
                if (val1 != null && val1.startsWith("1:")) return true;
                String val2 = Settings.System.getString(ctx.getContentResolver(), "gamecube_frame_interpolation");
                if (val2 != null && val2.startsWith("1:")) return true;
                int val3 = Settings.System.getInt(ctx.getContentResolver(), "nova_memc_status", 0);
                if (val3 == 1) return true;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    static boolean isForce144DisplayEnabled(HookRuntime r, Context ctx) {
        if (ctx == null && r != null) {
            ctx = getLiveContext(r);
        }
        if (ctx != null) {
            try {
                return Settings.System.getInt(ctx.getContentResolver(), KEY_FORCE_144_HUD_DISPLAY, 0) == 1;
            } catch (Throwable ignored) {}
        }
        return false;
    }

    static boolean shouldForce144Hud(HookRuntime r, Context ctx) {
        return isForce144DisplayEnabled(r, ctx) && isMemcActive(r, ctx);
    }

    static void toggleForce144Display(final Context ctx) {
        if (ctx == null) return;
        try {
            final boolean newState = Settings.System.getInt(ctx.getContentResolver(), KEY_FORCE_144_HUD_DISPLAY, 0) != 1;
            Settings.System.putInt(ctx.getContentResolver(), KEY_FORCE_144_HUD_DISPLAY, newState ? 1 : 0);
            new Handler(Looper.getMainLooper()).post(new Runnable() {
                @Override
                public void run() {
                    try {
                        Toast.makeText(
                            ctx.getApplicationContext() != null ? ctx.getApplicationContext() : ctx,
                            newState
                                ? "Đã BẬT gán cứng hiển thị 144 FPS nội suy trên HUD"
                                : "Đã TẮT gán cứng 144 FPS (HUD hiện FPS thực tế)",
                            Toast.LENGTH_SHORT
                        ).show();
                    } catch (Throwable ignored) {}
                }
            });
        } catch (Throwable ignored) {}
    }

    static boolean isSmallWindowApp(String forePkg, Context ctx) {
        if (forePkg == null || forePkg.isEmpty()) return false;
        String lower = forePkg.toLowerCase();
        if (lower.contains("smartmultiwindow") || lower.contains("freeform")
                || lower.contains("zalo") || lower.contains("messenger")
                || lower.contains("calculator") || lower.contains("browser")
                || lower.contains("floating") || lower.contains("stash")
                || lower.contains("miniapp") || lower.contains("wechat")
                || lower.contains("notification") || lower.contains("systemui")
                || lower.contains("upslide") || lower.contains("gamecube")
                || lower.contains("notes") || lower.contains("telegram")
                || lower.contains("discord") || lower.contains("tiktok")
                || lower.contains("facebook")) {
            return true;
        }
        if (isSmallWindowActive(ctx)) {
            return true;
        }
        try {
            ClassLoader cl = ctx != null ? ctx.getClassLoader() : Neo10UniversalUnlockState.class.getClassLoader();
            Class<?> pnuCls = Class.forName("com.vivo.common.utils.PackageNameUtils", true, cl);
            Method m = pnuCls.getMethod("getCurrentFreeFormPkg");
            Object res = m.invoke(null);
            if (res instanceof String) {
                String ffPkg = (String) res;
                if (ffPkg != null && !ffPkg.isEmpty() && (ffPkg.equals(forePkg) || forePkg.contains(ffPkg))) {
                    return true;
                }
            }
        } catch (Throwable ignored) {}
        if (ctx != null) {
            try {
                Class<?> pnuCls = Class.forName("com.vivo.common.utils.PackageNameUtils", true, ctx.getClassLoader());
                Method m = pnuCls.getMethod("getVivoFreeformTasksInfoList", Context.class);
                Object res = m.invoke(null, ctx);
                if (res instanceof List) {
                    List<?> list = (List<?>) res;
                    if (!list.isEmpty()) {
                        for (Object o : list) {
                            if (o != null && (o.equals(forePkg) || forePkg.contains(o.toString()))) {
                                return true;
                            }
                        }
                    }
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    static boolean isLauncher(String forePkg) {
        if (forePkg == null) return false;
        String lower = forePkg.toLowerCase();
        return lower.contains("launcher") || lower.contains("home")
                || forePkg.equals("com.bbk.launcher2") || forePkg.equals("com.android.launcher3");
    }

    static boolean isSmallWindowActive(Context ctx) {
        if (ctx == null) {
            ctx = sCapturedContext;
        }
        if (ctx != null) {
            try {
                ContentResolver cr = ctx.getContentResolver();
                if (Settings.System.getInt(cr, "smartmultiwindow_freeform_external_mode", 0) == 1) return true;
                if (Settings.System.getInt(cr, "smartmultiwindow_freeform", 0) == 1) return true;
                if (Settings.System.getInt(cr, "smartmultiwindow_direct_freeform", 0) == 1) return true;
            } catch (Throwable ignored) {}
        }
        try {
            ClassLoader cl = ctx != null ? ctx.getClassLoader() : Neo10UniversalUnlockState.class.getClassLoader();
            Class<?> pnuCls = Class.forName("com.vivo.common.utils.PackageNameUtils", true, cl);
            Method m = pnuCls.getMethod("getCurrentFreeFormPkg");
            Object res = m.invoke(null);
            if (res instanceof String && !((String) res).isEmpty()) {
                return true;
            }
        } catch (Throwable ignored) {}
        if (ctx != null) {
            try {
                Class<?> pnuCls = Class.forName("com.vivo.common.utils.PackageNameUtils", true, ctx.getClassLoader());
                Method m = pnuCls.getMethod("getVivoFreeformTasksInfoList", Context.class);
                Object res = m.invoke(null, ctx);
                if (res instanceof List && !((List<?>) res).isEmpty()) {
                    return true;
                }
            } catch (Throwable ignored) {}
        }
        return false;
    }

    static void forceCleanUpInterpolation(Context ctx, int pid) {
        try {
            sIsInterpolationActive = false;
            if (ctx == null) {
                ctx = sCapturedContext;
            }
            if (ctx != null) {
                ContentResolver cr = ctx.getContentResolver();
                Settings.System.putString(cr, "gamecube_frame_interpolation", "0:-1:0:0:0");
                Settings.System.putString(cr, "gamecube_frame_interpolation_for_sr", "0:-1:0:0:0");
                Settings.System.putInt(cr, "nova_memc_status", 0);
                Settings.Global.putString(cr, "game_memc_request_touch_rate", "0");
                try {
                    Settings.Global.putInt(cr, "memc_main", 0);
                } catch (Throwable ignored) {}

                try {
                    Class<?> s0Cls = Class.forName("com.vivo.common.utils.s0", true, ctx.getClassLoader());
                    Method bMethod = s0Cls.getMethod("b", Context.class, Boolean.TYPE, Integer.TYPE, Integer.TYPE, int[].class, int[].class, int[].class);
                    bMethod.invoke(null, ctx, Boolean.FALSE, Integer.valueOf(-1), Integer.valueOf(pid > 0 ? pid : 0), new int[]{0}, new int[]{0}, new int[]{0});
                } catch (Throwable ignored) {}
            }
        } catch (Throwable ignored) {}
    }
}
