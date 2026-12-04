package com.hz.tile;

import android.content.ContentResolver;
import android.hardware.display.DisplayManager;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.Display;

public class HzTileService extends TileService {

    private static final float LOW = 60f;

    @Override
    public void onStartListening() {
        update(false);
    }

    @Override
    public void onClick() {
        float max = maxHz();
        float target = isHigh(max) ? LOW : max;
        ContentResolver cr = getContentResolver();
        try {
            // AOSP / Pixel / большинство прошивок
            Settings.System.putFloat(cr, "min_refresh_rate", target);
            Settings.System.putFloat(cr, "peak_refresh_rate", target);
            // Xiaomi / HyperOS / MIUI
            Settings.System.putInt(cr, "user_refresh_rate", Math.round(target));
            update(false);
        } catch (Exception e) {
            update(true);
        }
    }

    private float maxHz() {
        float max = LOW;
        DisplayManager dm = getSystemService(DisplayManager.class);
        Display d = dm.getDisplay(Display.DEFAULT_DISPLAY);
        for (Display.Mode m : d.getSupportedModes()) {
            if (m.getRefreshRate() > max) max = m.getRefreshRate();
        }
        return Math.round(max);
    }

    private boolean isHigh(float max) {
        float peak = Settings.System.getFloat(getContentResolver(), "peak_refresh_rate", max);
        return peak >= max - 0.5f;
    }

    private void update(boolean error) {
        Tile t = getQsTile();
        if (t == null) return;
        float max = maxHz();
        boolean high = isHigh(max);
        t.setLabel(getString(R.string.tile_label));
        if (error) {
            t.setState(Tile.STATE_UNAVAILABLE);
            t.setSubtitle("Нет прав");
        } else {
            t.setState(high ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
            t.setSubtitle(Math.round(high ? max : LOW) + " Гц");
        }
        t.updateTile();
    }
}
