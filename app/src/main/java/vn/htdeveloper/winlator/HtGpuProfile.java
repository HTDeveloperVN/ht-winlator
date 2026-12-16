package vn.htdeveloper.winlator;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import org.json.JSONObject;

// HT_WV13_RESUME: tu nhan GPU + nhan profile HT chinh gui qua extra.
// Mali/unknown: Wrapper-v2, KHONG Turnip. Adreno: Wrapper-v2 + Turnip.
// May yeu/game nang: 960x544 FPS30. May kha: 1280x720 FPS60.
public final class HtGpuProfile {
    private HtGpuProfile() {}

    public static String gpuFamily() {
        String s = (Build.HARDWARE + " " + Build.BOARD + " " + Build.MODEL
                + " " + Build.MANUFACTURER).toLowerCase();
        if (Build.VERSION.SDK_INT >= 31) {
            try { s += " " + String.valueOf(Build.SOC_MODEL).toLowerCase(); }
            catch (Exception ignored) {}
        }
        if (s.contains("xclipse")) return "unknown";
        if (s.contains("adreno") || s.contains("snapdragon")
                || s.contains("qcom") || s.contains("qualcomm")) return "adreno";
        if (s.contains("mali") || s.contains("dimensity") || s.contains("mediatek")
                || s.contains("tensor") || s.contains("kirin")
                || s.contains("mt6") || s.contains("mt8") || s.contains("mt9"))
            return "mali";
        return "unknown";
    }

    public static boolean useTurnip() { return "adreno".equals(gpuFamily()); }

    public static String graphicsDriver() { return "wrapper-v2"; }

    public static String dxWrapper() { return "dxvk"; }

    // Luu profile HT chinh gui (ht_profile_json/ht_game_root/ht_save_dir)
    // de container/shortcut dung lai, save dung thu muc game.
    public static void storeFromIntent(Context ctx, Intent intent) {
        if (ctx == null || intent == null) return;
        try {
            String json = intent.getStringExtra("ht_profile_json");
            SharedPreferences.Editor e =
                    ctx.getSharedPreferences("ht_gpu_profile", Context.MODE_PRIVATE).edit();
            e.putString("gpuFamily", gpuFamily());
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
                e.putInt("height", o.optInt("height", 540));
                e.putInt("fpsCap", o.optInt("fpsCap", 30));
                if (o.has("gameRoot")) e.putString("gameRoot", o.optString("gameRoot"));
                if (o.has("saveDir")) e.putString("saveDir", o.optString("saveDir"));
            }
            e.apply();
        } catch (Exception ignored) {}
    }
}
