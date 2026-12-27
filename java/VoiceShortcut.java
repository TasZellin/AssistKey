package io.github.taszellin.assistkey;

import android.content.Context;
import android.content.Intent;
import android.content.pm.ShortcutInfo;
import android.content.pm.ShortcutManager;
import android.graphics.drawable.Icon;
import java.util.Collections;

final class VoiceShortcut {
    private static final String ID = "voice_direct_v1";
    static final String ACTION = "io.github.taszellin.assistkey.DIRECT_ASSIST";

    static Intent launch(Context context) {
        // Ask before launch. Adding this flag in onCreate would be too late.
        return new Intent(context, MainActivity.class).setAction(ACTION)
                .addFlags(Intent.FLAG_ACTIVITY_NO_ANIMATION | Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_EXCLUDE_FROM_RECENTS);
    }

    private static ShortcutInfo info(Context context) {
        return new ShortcutInfo.Builder(context, ID)
                .setActivity(new android.content.ComponentName(context, MainActivity.class))
                .setShortLabel(context.getString(R.string.voice))
                .setIcon(Icon.createWithResource(context, R.drawable.ic_assist))
                .setIntent(launch(context)).build();
    }

    static void publish(Context context) {
        try {
            ShortcutManager manager = context.getSystemService(ShortcutManager.class);
            if (manager == null) return;
            for (ShortcutInfo existing : manager.getDynamicShortcuts()) {
                if (ID.equals(existing.getId())
                        && context.getString(R.string.voice).contentEquals(existing.getShortLabel())) return;
            }
            manager.addDynamicShortcuts(Collections.singletonList(info(context)));
        } catch (RuntimeException unavailable) {
            // A restricted launcher must not break ordinary app launches.
        }
    }

    static boolean pin(Context context) {
        try {
            ShortcutManager manager = context.getSystemService(ShortcutManager.class);
            return manager != null && manager.isRequestPinShortcutSupported()
                    && manager.requestPinShortcut(info(context), null);
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
}
