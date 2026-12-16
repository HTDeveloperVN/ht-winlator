package vn.htdeveloper.winlator;

import android.content.Context;
import android.os.Environment;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

// HT_WV15: log chan doan ghi thang ra Download/ht-winlator-resume.log
// (logcat Termux khong doc duoc log app khac). Xoay file khi > 512KB.
public final class HtDiagLog {
    private HtDiagLog() {}
    private static File logFile = null;
    private static boolean pathLogged = false;

    private static synchronized File file(Context ctx) {
        if (logFile != null) return logFile;
        try {
            File dl = Environment.getExternalStoragePublicDirectory(
                    Environment.DIRECTORY_DOWNLOADS);
            if (dl != null && (dl.exists() || dl.mkdirs())) {
                File f = new File(dl, "ht-winlator-resume.log");
                FileWriter w = new FileWriter(f, true); w.close();
                logFile = f; return logFile;
            }
        } catch (Throwable ignored) {}
        try {
            if (ctx != null) {
                File f = new File(ctx.getExternalFilesDir(null),
                        "ht-winlator-resume.log");
                logFile = f; return logFile;
            }
        } catch (Throwable ignored) {}
        return null;
    }

    public static synchronized void log(Context ctx, String msg) {
        try {
            File f = file(ctx);
            if (f == null) return;
            if (f.exists() && f.length() > 512 * 1024) {
                File old = new File(f.getParentFile(), f.getName() + ".old");
                if (old.exists()) old.delete();
                f.renameTo(old);
            }
            String ts = new SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)
                    .format(new Date());
            FileWriter w = new FileWriter(f, true);
            if (!pathLogged) {
                w.write(ts + " [HT_WV15] log=" + f.getAbsolutePath() + "\n");
                pathLogged = true;
            }
            w.write(ts + " [" + Thread.currentThread().getName() + "] " + msg + "\n");
            w.flush(); w.close();
        } catch (Throwable ignored) {}
    }
}
