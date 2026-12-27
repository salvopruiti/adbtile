package com.local.adbtile;

import android.content.Context;
import android.graphics.drawable.Icon;
import android.provider.Settings;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class AdbTileService extends TileService {

    static int isAdbEnabled(Context c) {
        try {
            return Settings.Global.getInt(c.getContentResolver(), Settings.Global.ADB_ENABLED, 0);
        } catch (Exception e) {
            return 0;
        }
    }

    static void setAdbEnabled(Context c, int value) {
        try {
            Settings.Global.putInt(c.getContentResolver(), Settings.Global.ADB_ENABLED, value);
        } catch (Exception ignored) {
        }
    }

    private void refresh() {
        Tile t = getQsTile();
        if (t == null) return;
        int on = isAdbEnabled(this);
        t.setState(on == 1 ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setLabel(getString(R.string.app_name));
        try {
            t.setIcon(Icon.createWithResource(this, R.drawable.ic_adb));
        } catch (Exception ignored) {
        }
        t.updateTile();
    }

    private void toggle() {
        int on = isAdbEnabled(this);
        setAdbEnabled(this, on == 1 ? 0 : 1);
        refresh();
    }

    @Override
    public void onStartListening() {
        refresh();
    }

    @Override
    public void onClick() {
        if (isLocked()) {
            unlockAndRun(new Runnable() {
                @Override
                public void run() {
                    toggle();
                }
            });
        } else {
            toggle();
        }
    }
}
