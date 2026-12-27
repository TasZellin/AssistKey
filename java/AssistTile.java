package io.github.taszellin.assistkey;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.TileService;
import android.widget.Toast;

@SuppressWarnings("deprecation")
public final class AssistTile extends TileService {
    @Override public void onClick() {
        super.onClick();
        if (isLocked()) unlockAndRun(this::launch);
        else launch();
    }

    private void launch() {
        Intent intent = VoiceShortcut.launch(this);
        try {
            if (Build.VERSION.SDK_INT >= 34) {
                startActivityAndCollapse(PendingIntent.getActivity(this, 0, intent,
                        PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT));
            } else {
                startActivityAndCollapse(intent);
            }
        } catch (RuntimeException unsupported) {
            Toast.makeText(this, R.string.failed, Toast.LENGTH_SHORT).show();
        }
    }
}
