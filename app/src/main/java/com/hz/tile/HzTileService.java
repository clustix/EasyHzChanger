package com.hz.tile;

import android.content.ContentResolver;
import android.content.pm.PackageManager;
import android.database.ContentObserver;
import android.hardware.display.DisplayManager;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.Display;

public class HzTileService extends TileService {

    private static final float LOW = 60f;
    private static final float EPSILON = 0.5f;

    private static final String KEY_MIN = "min_refresh_rate";
    private static final String KEY_PEAK = "peak_refresh_rate";
    private static final String KEY_USER = "user_refresh_rate";

    private ContentObserver observer;

    @Override
    public void onStartListening() {
        super.onStartListening();

        ContentResolver cr = getContentResolver();
        observer = new ContentObserver(new Handler(Looper.getMainLooper())) {
            @Override
            public void onChange(boolean selfChange) {
                update();
            }
        };
        cr.registerContentObserver(Settings.System.getUriFor(KEY_PEAK), false, observer);
        cr.registerContentObserver(Settings.System.getUriFor(KEY_MIN), false, observer);
        update();
    }

    @Override
    public void onStopListening() {
        if (observer != null) {
            getContentResolver().unregisterContentObserver(observer);
            observer = null;
        }
        super.onStopListening();
    }

    @Override
    public void onClick() {
        if (!canWrite()) {
            update();
            return;
        }

        float max = maxHz();
        float target = isHigh(max) ? LOW : max;
        try {
            apply(target);
        } catch (SecurityException e) {
            // Право могли отозвать после запуска модуля.
        }
        update();
    }

    /** Записать целевую частоту в системные настройки. */
    private void apply(float hz) {
        ContentResolver cr = getContentResolver();
        // Сначала peak, потом min: min не должен оказаться выше peak.
        Settings.System.putFloat(cr, KEY_PEAK, hz);
        Settings.System.putFloat(cr, KEY_MIN, hz);
        // Xiaomi / HyperOS / MIUI
        Settings.System.putInt(cr, KEY_USER, Math.round(hz));
    }

    private boolean canWrite() {
        return checkSelfPermission(
                android.Manifest.permission.WRITE_SECURE_SETTINGS)
                == PackageManager.PERMISSION_GRANTED;
    }

    private float maxHz() {
        DisplayManager dm = getSystemService(DisplayManager.class);
        Display display = dm == null ? null : dm.getDisplay(Display.DEFAULT_DISPLAY);
        if (display == null) {
            return LOW;
        }

        float max = LOW;
        for (Display.Mode mode : display.getSupportedModes()) {
            if (mode.getRefreshRate() > max) {
                max = mode.getRefreshRate();
            }
        }
        return Math.round(max);
    }

    private boolean isHigh(float max) {
        ContentResolver cr = getContentResolver();
        float peak = Settings.System.getFloat(cr, KEY_PEAK, -1f);
        if (peak < 0f) {
            peak = Settings.System.getFloat(cr, KEY_MIN, max);
        }
        return peak >= max - EPSILON;
    }

    private void update() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }

        tile.setLabel(getString(R.string.tile_label));

        if (!canWrite()) {
            tile.setState(Tile.STATE_UNAVAILABLE);
            tile.setSubtitle(getString(R.string.no_permission));
        } else {
            float max = maxHz();
            boolean high = isHigh(max);
            tile.setState(high ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            tile.setSubtitle(getString(R.string.hz_value, Math.round(high ? max : LOW)));
        }

        tile.updateTile();
    }
}
