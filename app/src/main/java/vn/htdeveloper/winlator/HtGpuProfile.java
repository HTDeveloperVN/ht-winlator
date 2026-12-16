package vn.htdeveloper.winlator;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONObject;
import vn.htdeveloper.winlator.core.GPUInformation;

// HT_WV15: tu nhan GPU that + profile ap duoc vao container htAuto.
// Mali/unknown/Xclipse: wrapper-v2, version System, KHONG Turnip.
// Adreno: wrapper-v2 + Turnip. May yeu/game nang: 960x544 FPS30.
public final class HtGpuProfile {
    private HtGpuProfile() {}
    private static String cachedFamily = null;
    private static String cachedRenderer = "";

    public static String renderer() {
        if (!cachedRenderer.isEmpty()) return cachedRenderer;
        try {
            String r = GPUInformation.getRenderer();
            if (r != null) cachedRenderer = r;
        } catch (Throwable ignored) {}
        return cachedRenderer;
    }

    public static String gpuFamily() {
        if (cachedFamily != null) return cachedFamily;
        String s = renderer().toLowerCase();
        if (s.contains("adreno")) { cachedFamily = "adreno"; return cachedFamily; }
        if (s.contains("mali")) { cachedFamily = "mali"; return cachedFamily; }
        if (s.contains("xclipse")) { cachedFamily = "unknown"; return cachedFamily; }
        s = (Build.HARDWARE + " " + Build.BOARD + " " + Build.MODEL + " "
                + Build.MANUFACTURER).toLowerCase();
        if (Build.VERSION.SDK_INT >= 31) {
            try { s += " " + String.valueOf(Build.SOC_MODEL).toLowerCase(); }
            catch (Throwable ignored) {}
        }
        if (s.contains("xclipse")) cachedFamily = "unknown";
        else if (s.contains("adreno") || s.contains("snapdragon") || s.contains("qcom")
                || s.contains("qualcomm") || s.matches(".*\\bsm[0-9]{4}.*"))
            cachedFamily = "adreno";
        else if (s.contains("mali") || s.contains("dimensity") || s.contains("mediatek")
                || s.contains("tensor") || s.contains("kirin")
                || s.contains("mt6") || s.contains("mt8") || s.contains("mt9"))
            cachedFamily = "mali";
        else cachedFamily = "unknown";
        return cachedFamily;
    }

    public static boolean useTurnip() { return "adreno".equals(gpuFamily()); }
    public static String graphicsDriver() { return "wrapper-v2"; }
    public static String dxWrapper() { return "dxvk"; }

    // graphicsDriverConfig dung GPU: Mali/unknown version=System + turnip=0.
    public static String graphicsDriverConfig() {
        if (useTurnip())
            return "version=System;blacklistedExtensions=;maxDeviceMemory=0"
                    + ";adrenotoolsTurnip=1;frameSync=Normal";
        return "version=System;blacklistedExtensions=;maxDeviceMemory=0"
                + ";adrenotoolsTurnip=0;frameSync=Normal";
    }

    // dxwrapperConfig co cap FPS that (framerate), khong de 0 = khong cap.
    public static String dxWrapperConfig(int fpsCap) {
        int fps = fpsCap > 0 ? fpsCap : 30;
        return "version=1.10.1,framerate=" + fps
                + ",maxDeviceMemory=0,async=0,asyncCache=0"
                + ",vkd3dVersion=2.12-0,vkd3dLevel=12_1";
    }

    // NW.js (RPG Maker MZ/MV desktop): GPU process Chromium hay crash/den
    // duoi Wine/Box64. NW_PRE_ARGS chen truoc chromium-args cua game,
    // khong sua file game khach. Legacy swiftshader (libEGL/libGLESv2)
    // dung --use-gl=angle --use-angle=gl.
    public static String nwPreArgs() {
        return "--in-process-gpu --disable-gpu-sandbox"
                + " --use-gl=angle --use-angle=gl"
                + " --disable-dev-shm-usage --no-first-run";
    }

    public static boolean isNwJsGame(java.io.File root) {
        if (root == null || !root.isDirectory()) return false;
        return new java.io.File(root, "package.json").isFile()
                && new java.io.File(root, "icudtl.dat").isFile()
                && (new java.io.File(root, "nw.dll").isFile()
                    || new java.io.File(root, "libEGL.dll").isFile());
    }

    public static void storeFromIntent(Context ctx, Intent intent) {
        if (ctx == null || intent == null) return;
        try {
            String json = intent.getStringExtra("ht_profile_json");
            SharedPreferences.Editor e =
                    ctx.getSharedPreferences("ht_gpu_profile", Context.MODE_PRIVATE).edit();
            e.putString("gpuFamily", gpuFamily());
            e.putString("renderer", renderer());
            e.putBoolean("useTurnip", useTurnip());
            e.putString("graphicsDriver", graphicsDriver());
            e.putString("dxWrapper", dxWrapper());
            String root = intent.getStringExtra("ht_game_root");
            String save = intent.getStringExtra("ht_save_dir");
            String exe = intent.getStringExtra("ht_game_exe");
            if (root != null) e.putString("gameRoot", root);
            if (save != null) e.putString("saveDir", save);
            if (exe != null) e.putString("exeName", exe);
            if (json != null) {
                e.putString("profileJson", json);
                JSONObject o = new JSONObject(json);
                e.putInt("width", o.optInt("width", 960));
                e.putInt("height", o.optInt("height", 544));
                e.putInt("fpsCap", o.optInt("fpsCap", 30));
                if (o.has("gameRoot")) e.putString("gameRoot", o.optString("gameRoot"));
                if (o.has("saveDir")) e.putString("saveDir", o.optString("saveDir"));
            }
            e.apply();
        } catch (Throwable ignored) {}
    }
}
