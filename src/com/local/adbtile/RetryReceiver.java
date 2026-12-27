package com.local.adbtile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class RetryReceiver extends BroadcastReceiver {

    public static final String ACTION = "com.local.adbtile.RETRY";

    @Override
    public void onReceive(Context context, Intent intent) {
        AdbTileService.setAdbEnabled(context, 1);
    }
}
