package io.github.taszellin.assistkey;

import android.app.Activity;
import android.app.StatusBarManager;
import android.content.ComponentName;
import android.content.Intent;
import android.graphics.drawable.Icon;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.Toast;

public final class GuideActivity extends Activity {
    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        setContentView(R.layout.guide);
        VoiceShortcut.publish(this);
        findViewById(R.id.defaults).setOnClickListener(v -> {
            if (!open(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS) && !open(Settings.ACTION_SETTINGS))
                toast(R.string.search);
        });
        findViewById(R.id.test).setOnClickListener(v -> startActivity(VoiceShortcut.launch(this)));
        findViewById(R.id.pin).setOnClickListener(v -> {
            if (!VoiceShortcut.pin(this)) toast(R.string.nopin);
        });
        findViewById(R.id.tile).setOnClickListener(v -> addTile());
    }

    private boolean open(String action) {
        try {
            startActivity(new Intent(action));
            return true;
        } catch (RuntimeException unavailable) {
            return false;
        }
    }

    private void addTile() {
        if (Build.VERSION.SDK_INT >= 33) {
            try {
                StatusBarManager bar = getSystemService(StatusBarManager.class);
                if (bar != null) {
                    bar.requestAddTileService(new ComponentName(this, AssistTile.class),
                            getString(R.string.tile), Icon.createWithResource(this, R.drawable.wave),
                            getMainExecutor(), result -> {
                                if (result == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED)
                                    toast(R.string.added);
                                else if (result != StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED)
                                    toast(R.string.manual);
                            });
                    return;
                }
            } catch (RuntimeException unavailable) {
                // Some vendor ROMs only offer manual editing.
            }
        }
        toast(R.string.manual);
    }

    private void toast(int message) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show();
    }
}
