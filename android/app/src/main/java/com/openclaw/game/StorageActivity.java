package com.openclaw.game;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;

import java.io.File;
import java.util.List;

// Launcher entry: when the game files are not installed yet and there is an SD card (or USB
// volume) besides the internal storage, asks where to install them, then starts the game.
public class StorageActivity extends Activity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        final List<GameStorage.Volume> volumes = GameStorage.volumes(this);
        File root = GameStorage.root(this);
        if (volumes.size() < 2 || (root != null && new File(root, "CLAW.REZ").isFile())) {
            startGame();
            return;
        }

        String[] labels = new String[volumes.size()];
        int current = 0;
        for (int i = 0; i < labels.length; i++) {
            GameStorage.Volume volume = volumes.get(i);
            labels[i] = (volume.internal ? "Internal storage" : "SD card / USB" + (labels.length > 2 ? " " + i : ""))
                + " - free: " + String.format(java.util.Locale.US, "%.1f", volume.free / 1073741824.0) + " GB";
            if (volume.dir.equals(root)) {
                current = i;
            }
        }
        new AlertDialog.Builder(this)
            .setTitle("Where to install the game files?")
            .setSingleChoiceItems(labels, current, (dialog, which) -> {
                GameStorage.choose(this, volumes.get(which).dir);
                dialog.dismiss();
                startGame();
            })
            .setOnCancelListener(dialog -> startGame())
            .show();
    }

    private void startGame() {
        startActivity(new Intent(this, OpenClawActivity.class));
        finish();
    }
}
