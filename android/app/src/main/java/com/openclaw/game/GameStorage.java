package com.openclaw.game;

import android.content.Context;
import android.os.Environment;

import java.io.File;
import java.util.ArrayList;
import java.util.List;

// Where the game files (CLAW.REZ, config, saves, logs) live: the app's folder
// Android/data/<package>/files on the internal storage (default) or on an SD card / USB
// volume, as chosen in StorageActivity. The native code reads the same folder from the
// OPENCLAW_EXTERNAL_ROOT environment variable (see MainLoop.cpp).
final class GameStorage {
    private static final String PREFERENCES = "storage";
    private static final String KEY = "dir";

    static final class Volume {
        final File dir;
        final boolean internal;
        final long free;

        Volume(File dir, boolean internal) {
            this.dir = dir;
            this.internal = internal;
            this.free = dir.getUsableSpace();
        }
    }

    private GameStorage() {
    }

    // Mounted volumes' app folders, the internal one first
    static List<Volume> volumes(Context context) {
        List<Volume> list = new ArrayList<>();
        File[] dirs = context.getExternalFilesDirs(null);
        for (int i = 0; dirs != null && i < dirs.length; i++) {
            File dir = dirs[i];
            if (dir == null || !Environment.MEDIA_MOUNTED.equals(Environment.getExternalStorageState(dir))) {
                continue;
            }
            if (!dir.isDirectory() && !dir.mkdirs()) {
                continue;
            }
            list.add(new Volume(dir, i == 0));
        }
        return list;
    }

    // The chosen volume's folder, the internal one by default or when the chosen volume is gone
    static File root(Context context) {
        String chosen = context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).getString(KEY, null);
        if (chosen != null) {
            for (Volume volume : volumes(context)) {
                if (volume.dir.getAbsolutePath().equals(chosen)) {
                    return volume.dir;
                }
            }
        }
        return context.getExternalFilesDir(null);
    }

    static void choose(Context context, File dir) {
        context.getSharedPreferences(PREFERENCES, Context.MODE_PRIVATE).edit()
            .putString(KEY, dir.getAbsolutePath()).commit();
    }

    // Tells the native code the folder, before its libraries are loaded
    static void exportToNative(Context context) {
        File root = root(context);
        if (root == null) {
            return;
        }
        try {
            android.system.Os.setenv("OPENCLAW_EXTERNAL_ROOT", root.getAbsolutePath(), true);
        } catch (android.system.ErrnoException e) {
            // the native code falls back to SDL's external storage path
        }
    }
}
