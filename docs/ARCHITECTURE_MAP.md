# GameCube Neo 10 Xposed Tool — Architecture Map

Quick navigation index for `com.khanhchi.gamecube.tools` targeting **vivo iQOO Neo 10 (`PD2425`, OriginOS 7 `PD2425_A_17.2.12.0`, Display IC `iQOO0301_DPIC1.0_Q2.0` / `nt72325`)** as well as OS6 fallback paths.

## 1. Source Layout (`C:\Users\ADMIN\Desktop\ToolIQOO\neo10_src\`)

All custom hook logic lives under `com/khanhchi/gamecube/tools/hooks/general/` and compiles into `apktool_v2_clean/smali_classes2/com/khanhchi/gamecube/tools/hooks/general/`:

| File | Responsibility | Key Entry Points |
|---|---|---|
| `Neo10UniversalUnlock.java` | Slim coordinator & public compatibility facade | `install(HookRuntime)`, forwarding helpers |
| `Neo10UniversalUnlockHelpers.java` | Reusable hook primitives & synthetic profile maps | `hookAlwaysTrue`, `hookAlwaysFalse`, `hookEmptyString`, `hookSyntheticOaB`, `createSyntheticOaB`, `createSafeTipMap` |
| `Neo10UniversalUnlockState.java` | Shared runtime state, Context lookup, HUD toggle, cleanup | `getLiveContext`, `isMemcActive`, `shouldForce144Hud`, `toggleForce144Display`, `isSmallWindowApp`, `forceCleanUpInterpolation` |
| `Neo10UniversalUnlockPerf.java` | Capability unlocks + Monster+ SM8650 perfLock watchdog | `installCapabilityHooks`, `installMonsterHooks`, `acquireMonsterLock`, `releaseMonsterLock`, `pauseMonsterHardwareLockOnExit` |
| `Neo10UniversalUnlockMemc.java` | Frame Interpolation (MEMC) 144 FPS hooks + profile synthesis | `installMemcHooks`, `installOs7Memc`, `installOs6Memc`, `injectFrameProfile`, `writeMemcSettings` |
| `Neo10UniversalUnlockFeatures.java` | GameCube 15.0 feature unlock suite (`OFFSCREEN_AUTO_PLAY` via `GAME_WATCH_HOOK -> FALSE`, no Macro) | `installFeatureHooks` |
| `Neo10UniversalUnlockVsr.java` | Super Resolution (VSR) unlock & SR profile synthesizer | `installVsrHooks`, `injectSrProfile` |
| `Neo10UniversalUnlockHud.java` | FPS HUD ("FPS nội suy" 144) & Q-Chip 144 description | `installHudHooks`, `installQChipDescriptionHooks` |
| `Neo10UniversalUnlockThermalTouchLed.java` | Thermal bypass, Touch Sampling High/Super Touch, CoolLight LED HUD toggle | `installThermalHooks`, `installTouchSamplingHooks`, `installCoolLightLedToggle` |

## 2. Smali Shell, Stubs & Build Pipeline

- **Xposed Entry (`apktool_v2_clean/smali_classes2/com/khanhchi/gamecube/tools/`):**
  - `ModuleEntry.smali`: Loads `GeneralHooks` into `com.vivo.gamecube` and `ThermalWatchHooks` into `com.vivo.gamewatch`.
  - `GeneralHooks.smali`: Calls `Neo10UniversalUnlock.install(HookRuntime)` at line 516.
  - `ThermalWatchHooks.smali`: Thermal bypass hooks inside `com.vivo.gamewatch`.
  - `HookRuntime.smali`, `HookLog.smali`, `DiagnosticThrottle.smali`: Hook wrapper, config snapshot, throttled logging.
- **Compile Stubs (`C:\Users\ADMIN\Desktop\ToolIQOO\stubs\src\`):**
  - `HookRuntime.java`, `ProfileCopies.java`, `XposedInterface.java`
- **Build Pipeline (`C:\Users\ADMIN\Desktop\ToolIQOO\tools\build_neo10_os7_safe_41.py`):**
  1. `javac` (`neo10_src/**/*.java` against `android.jar` + `stubs/src`)
  2. `d8` (`.class` -> `classes.dex`)
  3. `baksmali` (`classes.dex` -> `.smali`)
  4. Replace `Neo10UniversalUnlock*.smali` inside `apktool_v2_clean/smali_classes2/com/khanhchi/gamecube/tools/hooks/general/`
  5. `apktool.jar b` -> unsigned APK -> `uber-apk-signer.jar` -> signed APK
- **Backups:** Archived outside `neo10_src` at `C:\Users\ADMIN\Desktop\ToolIQOO\macro_backup\neo10_src_backups\`.

## 3. Target System Call Chain (OS7 `PD2425_A_17.2.12.0` Q2.0)

1. **GameCube (`com.vivo.gamecube`)** -> `FrameInterpolationController` (`com.vivo.gameassistant.frameinterpolation.h`) -> `of.h` / `of.i` / `of.j` -> `com.vivo.common.utils.s0.b()` / `s0.a()`.
2. **System Settings Bridge:** Writes `gamecube_frame_interpolation`, `gamecube_frame_interpolation_for_sr`, `nova_memc_status`, `game_memc_request_touch_rate`, `memc_main`.
3. **GameWatch (`com.vivo.gamewatch`)** -> `Lg0/b` (`i=false` on `iQOO0301_DPIC1.0_Q2.0`) -> `Lj0/l$a` (`ContentObserver` on `gamecube_frame_interpolation`) -> `Lj0/l` (`InterpolatedFpsAdjuster`) -> `Le0/a.o(0x102, int[])`.
4. **System Server (`vivo-services.jar`)** -> `VivoDisplayEnhanceManagerService` -> `DisplayEnhanceNovaUsecaseController` -> `NovaUsecaseControllerV3.setDisplayEnhanceConfigure(0x102, ...)` -> `accquireFpsSafely` + `confirmFinalFps` + `setUsecaseBlock` -> `VisdisplaySetting`.
