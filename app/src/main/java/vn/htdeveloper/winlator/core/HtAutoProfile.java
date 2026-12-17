package vn.htdeveloper.winlator.core;

import java.io.BufferedReader;
import java.io.FileReader;
import java.util.Locale;

/** HT: tu chon cau hinh container theo GPU/CPU/RAM may khach. Chi ap cho container moi. */
public final class HtAutoProfile {
    private HtAutoProfile() {}
    private static String renderer() {
        try { String r = GPUInformation.getRenderer(); return r == null ? "" : r.toLowerCase(Locale.ENGLISH); }
        catch (Throwable t) { return ""; }
    }
    public static boolean isAdreno() { return renderer().contains("adreno"); }
    public static boolean isMali() { String r = renderer(); return r.contains("mali") || r.contains("immortalis"); }
    public static long totalRamMb() {
        try (BufferedReader br = new BufferedReader(new FileReader("/proc/meminfo"))) {
            String line = br.readLine();
            if (line != null) return Long.parseLong(line.replaceAll("[^0-9]", "")) / 1024;
        } catch (Throwable ignored) {}
        return 4096;
    }
    public static int cores() { return Math.max(1, Runtime.getRuntime().availableProcessors()); }
    public static String screenSize() {
        long ram = totalRamMb();
        if (ram >= 7500) return "1280x720";
        if (ram >= 5500) return "960x544";
        return "800x450";
    }
    public static String graphicsDriver() { return "wrapper"; }
    public static String graphicsDriverConfig(String base) {
        // Turnip chi cho Adreno; Mali/unknown tat de tranh den man hinh
        String v = isAdreno() ? "1" : "0";
        return base.replace("adrenotoolsTurnip=1", "adrenotoolsTurnip=" + v).replace("adrenotoolsTurnip=0", "adrenotoolsTurnip=" + v);
    }
    public static String dxwrapper() {
        if (isAdreno()) return "dxvk";
        if (isMali() && totalRamMb() >= 5500) return "dxvk";
        return "wined3d";
    }
    public static String box64Preset() {
        long ram = totalRamMb();
        if (ram < 3500) return "STABILITY";
        if (ram >= 7500 && cores() >= 8) return "PERFORMANCE";
        return "COMPATIBILITY";
    }
    public static String envVars(String base) {
        if (isAdreno()) return base;
        return base.replace(" TU_DEBUG=noconform,sysmem", "");
    }
}
