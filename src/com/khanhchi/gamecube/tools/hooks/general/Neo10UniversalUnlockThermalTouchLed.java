package com.khanhchi.gamecube.tools.hooks.general;

import android.content.Context;
import com.khanhchi.gamecube.tools.hooks.HookRuntime;
import io.github.libxposed.api.XposedInterface;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

/**
 * Thermal throttling bypass, touch sampling / Super Touch unlock, and CoolLight LED -> HUD 144 FPS toggle.
 */
final class Neo10UniversalUnlockThermalTouchLed {

    private Neo10UniversalUnlockThermalTouchLed() {}

    static void installThermalHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (isOs7) {
            try {
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "X0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, Double.TYPE);
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "V0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "y0", Double.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Double.valueOf(35.0d);
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "R0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Double.TYPE);

                Class<?> reasonClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.ChangeFrameReason");
                if (reasonClass != null) {
                    hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "u0", Void.TYPE, new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            Object reason = chain.getArg(0);
                            if (reason != null && reason.toString().contains("TEMPERATURE")) {
                                hookRuntime.log("[Neo10Unlock] BLOCKED FrameInterpolation shutdown from: " + reason);
                                return null;
                            }
                            return chain.proceed();
                        }
                    }, reasonClass);
                }
                hookRuntime.log("[Neo10Unlock] Hooked OS7 FrameInterpolationController thermal methods (X0, V0, y0, R0, u0)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_thermal_h", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "N1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, Integer.TYPE);
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "C1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Integer.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 SuperResolution thermal methods (N1, C1)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_thermal_sr_m", th);
            }
        } else {
            try {
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "I0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, Double.TYPE);
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "G0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "o0", Double.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Double.valueOf(35.0d);
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "D0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Double.TYPE);

                Class<?> reasonClass = hookRuntime.type("com.vivo.gameassistant.frameinterpolation.ChangeFrameReason");
                if (reasonClass != null) {
                    hookRuntime.hook("com.vivo.gameassistant.frameinterpolation.h", "l0", Void.TYPE, new XposedInterface.Hooker() {
                        public Object intercept(XposedInterface.Chain chain) throws Throwable {
                            Object reason = chain.getArg(0);
                            if (reason != null && reason.toString().contains("TEMPERATURE")) {
                                hookRuntime.log("[Neo10Unlock] BLOCKED FrameInterpolation shutdown from: " + reason);
                                return null;
                            }
                            return chain.proceed();
                        }
                    }, reasonClass);
                }
                hookRuntime.log("[Neo10Unlock] Hooked OS6 FrameInterpolationController thermal methods (I0, G0, o0, D0, l0)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_thermal_h", th);
            }

            try {
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "r1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, Integer.TYPE);
                hookRuntime.hook("com.vivo.gameassistant.superresolution.m", "h1", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Integer.TYPE);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 SuperResolution thermal methods (r1, h1)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_thermal_sr_m", th);
            }
        }

        // TemperatureHelper & com.vivo.common.e (common)
        try {
            hookRuntime.hook("com.vivo.common.utils.TemperatureHelper", "f", double[].class, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return new double[]{35.0d, 35.0d};
                }
            });
            Class<?> temperTypeClass = hookRuntime.type("com.vivo.common.utils.TemperatureHelper$TemperType");
            if (temperTypeClass != null) {
                hookRuntime.hook("com.vivo.common.utils.TemperatureHelper", "h", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, temperTypeClass, Double.TYPE);
            }
            hookRuntime.log("[Neo10Unlock] Hooked TemperatureHelper (f, h)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_thermal_temphelper", th);
        }

        try {
            hookRuntime.hook("com.vivo.common.e", "b", Double.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return Double.valueOf(35.0d);
                }
            });
            hookRuntime.hook("com.vivo.common.e", "c", Integer.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return 35;
                }
            }, Context.class);
            hookRuntime.hook("com.vivo.common.e", "a", Integer.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) {
                    return 350;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked com.vivo.common.e (a, b, c)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_thermal_commone", th);
        }
    }

    static void installTouchSamplingHooks(final HookRuntime hookRuntime, boolean isOs7) {
        if (isOs7) {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.a", "d");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.a", "e");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.a", "f");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.a", "g");
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.b", "f", String.class);
            try {
                hookRuntime.hook("com.vivo.common.gamemanipulation.b", "e", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Context.class, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 gamemanipulation.b.e(Context, String) -> TRUE");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_gamemanip_b_e", th);
            }

            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "o", String.class);
            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "i", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                }, Context.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "l", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                }, Context.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "f", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                }, String.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "d", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 samplingrate.i (i, l, f, d)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_os7_sampling_i", th);
            }
        } else {
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.a", "b", String.class);
            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.common.gamemanipulation.b", "f", String.class);
            try {
                hookRuntime.hook("com.vivo.common.gamemanipulation.b", "e", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.TRUE;
                    }
                }, Context.class, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 gamemanipulation.b.e(Context, String) -> TRUE");
            } catch (Throwable th) {
                hookRuntime.error("neo10_gamemanip_b_e", th);
            }

            Neo10UniversalUnlockHelpers.hookAlwaysTrue(hookRuntime, "com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "m", String.class);
            try {
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "i", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                }, Context.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "f", Integer.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return 2;
                    }
                }, String.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.i", "d", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return Boolean.FALSE;
                    }
                }, String.class);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 samplingrate.i (m, i, f, d)");
            } catch (Throwable th) {
                hookRuntime.error("neo10_sampling_i_d", th);
            }
        }

        try {
            Class<?> samplingRateTypeClass = hookRuntime.type("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.SamplingRateType");
            if (samplingRateTypeClass != null) {
                final Object highEnum = samplingRateTypeClass.getField("HIGH").get(null);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.c", "f", samplingRateTypeClass, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return highEnum;
                    }
                }, String.class);
                hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.c", "d", samplingRateTypeClass, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) {
                        return highEnum;
                    }
                });
                hookRuntime.log("[Neo10Unlock] Hooked samplingrate.c (f, d) -> SamplingRateType.HIGH");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_touch_sampling_type", th);
        }

        try {
            hookRuntime.hook("com.vivo.gameassistant.homegui.sideslide.panels.performance.samplingrate.SamplingRateView", "onAttachedToWindow", Void.TYPE, new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    Object view = chain.getThisObject();
                    try {
                        Field kField = view.getClass().getDeclaredField("k");
                        kField.setAccessible(true);
                        kField.setBoolean(view, false);
                    } catch (Throwable ignored) {}
                    Object res = chain.proceed();
                    try {
                        Field eField = view.getClass().getDeclaredField("e");
                        eField.setAccessible(true);
                        Object seekBar = eField.get(view);
                        if (seekBar != null) {
                            Method setGear = seekBar.getClass().getMethod("setGearPosition", Integer.TYPE);
                            setGear.invoke(seekBar, 2);
                        }
                    } catch (Throwable ignored) {}
                    return res;
                }
            });
            hookRuntime.log("[Neo10Unlock] Hooked SamplingRateView.onAttachedToWindow -> force GearPosition 2 (HIGH)");
        } catch (Throwable th) {
            hookRuntime.error("neo10_sampling_view_attach", th);
        }
    }

    static void installCoolLightLedToggle(final HookRuntime hookRuntime, boolean isOs7) {
        try {
            XposedInterface.Hooker toggle144Hooker = new XposedInterface.Hooker() {
                public Object intercept(XposedInterface.Chain chain) throws Throwable {
                    try {
                        Context ctx = Neo10UniversalUnlockState.getAssistantContext(hookRuntime);
                        if (ctx == null && chain.getThisObject() != null) {
                            try {
                                Field aF = chain.getThisObject().getClass().getDeclaredField("a");
                                aF.setAccessible(true);
                                ctx = (Context) aF.get(chain.getThisObject());
                            } catch (Throwable ignored) {}
                        }
                        if (ctx != null) {
                            Neo10UniversalUnlockState.toggleForce144Display(ctx);
                        }
                    } catch (Throwable t) {
                        hookRuntime.error("coollight_toggle_144", t);
                    }
                    return null;
                }
            };

            if (isOs7) {
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "M0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return Boolean.TRUE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "L0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "S0", Void.TYPE, toggle144Hooker);
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "T0", Void.TYPE, toggle144Hooker);
                hookRuntime.log("[Neo10Unlock] Hooked OS7 CoolLight (M0, L0, S0, T0) -> HUD 144 Toggle Switch");
            } else {
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "C0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return Boolean.TRUE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "B0", Boolean.TYPE, new XposedInterface.Hooker() {
                    public Object intercept(XposedInterface.Chain chain) throws Throwable {
                        return Boolean.FALSE;
                    }
                });
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "M0", Void.TYPE, toggle144Hooker);
                hookRuntime.hook("com.vivo.gameassistant.coollight.a", "N0", Void.TYPE, toggle144Hooker);
                hookRuntime.log("[Neo10Unlock] Hooked OS6 CoolLight (C0, B0, M0, N0) -> HUD 144 Toggle Switch");
            }
        } catch (Throwable th) {
            hookRuntime.error("neo10_coollight_toggle", th);
        }
    }
}
