package io.github.taszellin.assistkey;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Toast;

/** Foreground launcher for Android's currently selected assistant. */
@SuppressWarnings("deprecation")
public final class MainActivity extends Activity {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean started;
    private boolean accepted;
    private int attempts;
    private final Runnable close = new Runnable() {
        @Override public void run() { exitNow(); }
    };
    private final Runnable request = new Runnable() {
        @Override public void run() {
            if (isFinishing() || isDestroyed() || accepted) return;
            if (!hasWindowFocus()) {
                exitNow();
                return;
            }
            attempts++;
            try {
                accepted = showAssist(new Bundle());
            } catch (RuntimeException error) {
                decline();
                return;
            }
            if (accepted) {
                // Do not hold the launcher open while the assistant animates in.
                exitNow();
            } else if (attempts == 1) {
                // A focused window can be reported before the first frame is visible.
                handler.postDelayed(this, 100);
            } else {
                decline();
            }
        }
    };

    @Override protected void onCreate(Bundle state) {
        super.onCreate(state);
        if (Build.VERSION.SDK_INT >= 34) {
            overrideActivityTransition(OVERRIDE_TRANSITION_OPEN, 0, 0);
            overrideActivityTransition(OVERRIDE_TRANSITION_CLOSE, 0, 0);
        }
        overridePendingTransition(0, 0);
        Window w = getWindow();
        w.setBackgroundDrawableResource(android.R.color.transparent);
        w.clearFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
        w.setDimAmount(0f);
        if (Build.VERSION.SDK_INT >= 31) {
            w.clearFlags(WindowManager.LayoutParams.FLAG_BLUR_BEHIND);
            w.setBackgroundBlurRadius(0);
            WindowManager.LayoutParams params = w.getAttributes();
            params.setBlurBehindRadius(0);
            w.setAttributes(params);
        }
        w.setWindowAnimations(0);
        w.addFlags(WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
                | WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL);
        w.setLayout(1, 1);
        handler.postDelayed(close, 1800);
        if (!VoiceShortcut.ACTION.equals(getIntent().getAction())) VoiceShortcut.publish(this);
    }

    @Override public void onWindowFocusChanged(boolean focused) {
        super.onWindowFocusChanged(focused);
        if (isFinishing() || isDestroyed()) return;
        if (focused && !started) {
            started = true;
            handler.post(request);
        }
    }

    private void decline() {
        Toast.makeText(this, R.string.failed, Toast.LENGTH_SHORT).show();
        exitNow();
    }
    private void exitNow() {
        handler.removeCallbacksAndMessages(null);
        if (!isFinishing() && !isDestroyed()) {
            finish();
            overridePendingTransition(0, 0);
        }
    }
    @Override protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }
}
