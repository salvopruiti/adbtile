package com.local.adbtile;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.os.SystemClock;

public class BootReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if (Intent.ACTION_BOOT_COMPLETED.equals(intent.getAction())) {
            AdbTileService.setAdbEnabled(context, 1);
            schedule(context, 20000);
            schedule(context, 60000);
        }
    }

    private void schedule(Context context, long delayMs) {
        try {
            AlarmManager am = (AlarmManager) context.getSystemService(Context.ALARM_SERVICE);
            if (am == null) return;
            Intent ri = new Intent(context, RetryReceiver.class).setAction(RetryReceiver.ACTION);
            PendingIntent pi = PendingIntent.getBroadcast(
                    context,
                    (int) (delayMs / 1000),
                    ri,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            am.setExactAndAllowWhileIdle(
                    AlarmManager.ELAPSED_REALTIME_WAKEUP,
                    SystemClock.elapsedRealtime() + delayMs,
                    pi);
        } catch (Exception ignored) {
        }
    }
}
