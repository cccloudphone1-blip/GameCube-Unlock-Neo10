import os
import re
import sys
import glob
import shutil
import subprocess
import zipfile

BASE_DIR = r"C:\Users\ADMIN\Desktop\ToolIQOO"
APKTOOL_CLEAN_DIR = os.path.join(BASE_DIR, "apktool_v2_clean")
SMALI_DIR = os.path.join(APKTOOL_CLEAN_DIR, "smali_classes2")
TOOLS_DIR = os.path.join(BASE_DIR, "tools")

ANDROID_JAR = r"C:\Users\ADMIN\Documents\android-sdk\platforms\android-34-ext12\android.jar"
D8_JAR = r"C:\Users\ADMIN\AppData\Local\Android\Sdk\build-tools\36.0.0\lib\d8.jar"
BAKSMALI_JAR = r"C:\Users\ADMIN\Documents\android-sdk\baksmali.jar"
APKTOOL_JAR = os.path.join(TOOLS_DIR, "apktool.jar")
UBER_SIGNER_JAR = os.path.join(TOOLS_DIR, "uber-apk-signer.jar")
AAPT2_EXE = r"C:\Users\ADMIN\AppData\Local\Android\Sdk\build-tools\36.0.0\aapt2.exe"

def step1_update_version():
    print("=== Step 1: Updating apktool.yml to Build 41 (0.1.41) ===")
    apktool_yml = os.path.join(APKTOOL_CLEAN_DIR, "apktool.yml")
    with open(apktool_yml, "r", encoding="utf-8") as f:
        yml = f.read()
    yml = re.sub(r'versionCode:\s*\d+', 'versionCode: 41', yml)
    yml = re.sub(r'versionName:\s*[\d\.]+', 'versionName: 0.1.41', yml)
    with open(apktool_yml, "w", encoding="utf-8") as f:
        f.write(yml)
    print("[OK] Updated apktool.yml to versionCode: 41, versionName: 0.1.41")

def step2_compile_and_baksmali():
    print("=== Step 2: Compiling Java Sources (javac -> d8 -> baksmali) ===")
    stub_dir = os.path.join(BASE_DIR, "stubs", "src")
    src_pkg_dir = os.path.join(BASE_DIR, "neo10_src", "com", "khanhchi", "gamecube", "tools", "hooks", "general")
    java_files = glob.glob(os.path.join(src_pkg_dir, "*.java"))
    print(f"Compiling Java files: {java_files}")

    bin_dir = os.path.join(BASE_DIR, "stubs", "bin_41")
    if os.path.exists(bin_dir):
        shutil.rmtree(bin_dir)
    os.makedirs(bin_dir, exist_ok=True)

    cp = f"{ANDROID_JAR};{stub_dir}"
    javac_cmd = ["javac", "-encoding", "UTF-8", "-cp", cp, "-sourcepath", stub_dir, "-d", bin_dir] + java_files
    res = subprocess.run(javac_cmd, capture_output=True, text=True, errors="replace")
    if res.returncode != 0:
        print("javac failed:\n", res.stderr)
        sys.exit(1)
    print("[OK] javac compilation succeeded.")

    dex_dir = os.path.join(BASE_DIR, "stubs", "dex_41")
    if os.path.exists(dex_dir):
        shutil.rmtree(dex_dir)
    os.makedirs(dex_dir, exist_ok=True)

    class_files = glob.glob(os.path.join(bin_dir, "com", "khanhchi", "gamecube", "tools", "hooks", "general", "*.class"))
    d8_cmd = ["java", "-cp", D8_JAR, "com.android.tools.r8.D8", "--output", dex_dir] + class_files
    res = subprocess.run(d8_cmd, capture_output=True, text=True, errors="replace")
    if res.returncode != 0:
        print("d8 failed:\n", res.stderr)
        sys.exit(1)
    print("[OK] d8 conversion to dex succeeded.")

    classes_dex = os.path.join(dex_dir, "classes.dex")
    baksmali_out = os.path.join(BASE_DIR, "stubs", "smali_out_41")
    if os.path.exists(baksmali_out):
        shutil.rmtree(baksmali_out)
    os.makedirs(baksmali_out, exist_ok=True)

    baksmali_cmd = ["java", "-jar", BAKSMALI_JAR, "d", classes_dex, "-o", baksmali_out]
    res = subprocess.run(baksmali_cmd, capture_output=True, text=True, errors="replace")
    if res.returncode != 0:
        print("baksmali failed:\n", res.stderr)
        sys.exit(1)
    print("[OK] baksmali disassembly succeeded.")

    target_dest_dir = os.path.join(SMALI_DIR, "com", "khanhchi", "gamecube", "tools", "hooks", "general")
    os.makedirs(target_dest_dir, exist_ok=True)
    for old_f in os.listdir(target_dest_dir):
        if old_f.startswith("Neo10UniversalUnlock") or old_f.startswith("FreeFireMacroOverlay"):
            os.remove(os.path.join(target_dest_dir, old_f))

    src_smali_dir = os.path.join(baksmali_out, "com", "khanhchi", "gamecube", "tools", "hooks", "general")
    copied = 0
    for f in os.listdir(src_smali_dir):
        if f.startswith("Neo10UniversalUnlock") or f.startswith("FreeFireMacroOverlay"):
            shutil.copy2(os.path.join(src_smali_dir, f), os.path.join(target_dest_dir, f))
            copied += 1
    print(f"[OK] Deployed {copied} newly generated Smali files into {target_dest_dir}")

def step3_clean_build_cache():
    print("=== Step 3: Cleaning Old Build Cache & Stale Profiles ===")
    build_dir = os.path.join(APKTOOL_CLEAN_DIR, "build")
    if os.path.exists(build_dir):
        shutil.rmtree(build_dir)
        print("[OK] Removed apktool_v2_clean/build cache.")

    dexopt_dir = os.path.join(APKTOOL_CLEAN_DIR, "assets", "dexopt")
    if os.path.exists(dexopt_dir):
        shutil.rmtree(dexopt_dir)
        print("[OK] Removed stale assets/dexopt baseline profiles.")

def step4_rebuild_apk():
    print("=== Step 4: Rebuilding APK with Apktool ===")
    out_apk = os.path.join(BASE_DIR, "GameCube_Unlock_Neo10_OS7_unsigned_41.apk")
    if os.path.exists(out_apk):
        os.remove(out_apk)

    cmd = ["java", "-jar", APKTOOL_JAR, "b", APKTOOL_CLEAN_DIR, "-o", out_apk]
    res = subprocess.run(cmd, capture_output=True, text=True, errors="replace")
    if res.returncode != 0:
        print("apktool build failed:\n", res.stderr, res.stdout)
        sys.exit(1)
    print(f"[OK] APK rebuild successful: {out_apk} ({os.path.getsize(out_apk):,} bytes)")
    return out_apk

def step5_sign_apk(unsigned_apk):
    print("=== Step 5: Signing APK with uber-apk-signer ===")
    output_dir = os.path.join(BASE_DIR, "output_41")
    if os.path.exists(output_dir):
        shutil.rmtree(output_dir)
    os.makedirs(output_dir, exist_ok=True)

    cmd = ["java", "-jar", UBER_SIGNER_JAR, "--apks", unsigned_apk, "-o", output_dir]
    res = subprocess.run(cmd, capture_output=True, text=True, errors="replace")
    if res.returncode != 0:
        print("uber-apk-signer failed:\n", res.stderr, res.stdout)
        sys.exit(1)

    signed_apks = glob.glob(os.path.join(output_dir, "*.apk"))
    if not signed_apks:
        print("ERROR: No signed APK found in output_41!")
        sys.exit(1)

    final_apk = os.path.join(BASE_DIR, "GameCube_Unlock_Neo10_OS7_Safe_41.apk")
    shutil.copy2(signed_apks[0], final_apk)
    if os.path.exists(unsigned_apk):
        os.remove(unsigned_apk)
    print(f"[OK] SUCCESS! Final signed APK ready at: {final_apk} ({os.path.getsize(final_apk):,} bytes)")
    return final_apk

def step6_verify_final_apk(apk_path):
    print("=== Step 6: Verification of Build 41 ===")
    with zipfile.ZipFile(apk_path, "r") as z:
        names = z.namelist()
        print(f"Total entries in APK: {len(names)}")
        dex2 = z.read("classes2.dex") if "classes2.dex" in names else b""
        markers = [
            b"of.h", b"nf.a", b"cd.b", b"zc.f", b"zc.e", b"createSafeTipMap", b"1:1:0:48:144",
            b"ALL REMAINING GAMECUBE 15.0 FEATURES HOOKED SUCCESSFULLY",
            b"HUD 144 Toggle Switch",
            b"GAME_WATCH_HOOK"
        ]
        for marker in markers:
            print(f"  classes2.dex contains {marker.decode(errors='replace')}: {marker in dex2}")

    res = subprocess.run([AAPT2_EXE, "dump", "badging", apk_path], capture_output=True, text=True, errors="replace")
    for l in res.stdout.splitlines()[:4]:
        print(f"  {l}")

if __name__ == "__main__":
    step1_update_version()
    step2_compile_and_baksmali()
    step3_clean_build_cache()
    unsigned = step4_rebuild_apk()
    final = step5_sign_apk(unsigned)
    step6_verify_final_apk(final)
    print("\n>>> BUILD 41 COMPLETED 100% CLEANLY <<<")
