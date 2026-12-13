package org.essenziale.runtime;

import android.app.DownloadManager;
import android.content.Context;
import android.os.Environment;
import android.util.Log;
import java.io.File;
import java.lang.reflect.Field;

/** Applies the selected public destination to Android's existing download request. */
public final class SettingsDownloads {
    private static final String[] PUBLIC_DIRECTORIES = {
        "Download", "Documents", "DCIM", "Pictures", "Movies", "Music", "Podcasts",
        "Alarms", "Notifications", "Ringtones", "Audiobooks", "Recordings"
    };

    private SettingsDownloads() {}

    private static String relative(File folder) throws Exception {
        String root = Environment.getExternalStorageDirectory().getCanonicalPath();
        String path = folder.getCanonicalPath();
        if (!path.startsWith(root + File.separator)) return null;
        return path.substring(root.length() + 1);
    }

    public static boolean isSupportedFolder(File folder) {
        try {
            String relative = relative(folder);
            if (relative == null || relative.isEmpty()) return false;
            String top = relative.split("/", 2)[0];
            for (String directory : PUBLIC_DIRECTORIES) if (directory.equals(top)) return true;
        } catch (Throwable ignored) {}
        return false;
    }

    public static void routeSystemDownload(DownloadManager.Request request, String defaultType, String defaultPath) {
        try {
            Class<?> contextHolder = Class.forName("n13");
            Field field = contextHolder.getDeclaredField("a");
            field.setAccessible(true);
            Context context = (Context) field.get(null);
            String selected = context.getSharedPreferences(context.getPackageName() + "_preferences", 0)
                    .getString(SettingsExtras.DOWNLOAD_FOLDER_PATH_KEY, null);
            if (selected != null && isSupportedFolder(new File(selected))) {
                String[] parts = relative(new File(selected)).split("/", 2);
                String name = new File(defaultPath).getName();
                String subPath = parts.length > 1 ? parts[1] + File.separator + name : name;
                request.setDestinationInExternalPublicDir(parts[0], subPath);
                return;
            }
        } catch (Throwable error) {
            Log.w("Essenziale", "Could not apply selected download destination", error);
        }
        request.setDestinationInExternalPublicDir(defaultType, defaultPath);
    }
}
