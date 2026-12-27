package com.local.adbtile;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {

    private TextView status;
    private Button toggle;
    private Button panel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (16 * getResources().getDisplayMetrics().density);
        root.setPadding(pad, pad, pad, pad);

        status = new TextView(this);
        status.setTextSize(16);
        root.addView(status);

        toggle = new Button(this);
        toggle.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int on = AdbTileService.isAdbEnabled(MainActivity.this);
                AdbTileService.setAdbEnabled(MainActivity.this, on == 1 ? 0 : 1);
                update();
            }
        });
        root.addView(toggle);

        panel = new Button(this);
        panel.setText("Apri pannello rapido");
        panel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                try {
                    Object sb = getSystemService(Context.STATUS_BAR_SERVICE);
                    sb.getClass().getMethod("expandNotificationsPanel").invoke(sb);
                } catch (Exception ignored) {
                }
            }
        });
        root.addView(panel);

        TextView tips = new TextView(this);
        tips.setTextSize(13);
        tips.setText("1) Concedi il permesso da PC: adb shell pm grant com.local.adbtile android.permission.WRITE_SECURE_SETTINGS\n2) Modifica riquadri nel pannello rapido e aggiungi la tile \"Debug USB\".\n3) Su MIUI abilita l'avvio automatico per l'app se vuoi il ripristino al boot.");
        root.addView(tips);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        update();
    }

    private void update() {
        int adb = AdbTileService.isAdbEnabled(this);
        boolean perm = checkSelfPermission("android.permission.WRITE_SECURE_SETTINGS")
                == PackageManager.PERMISSION_GRANTED;
        String s = "Debug USB: " + (adb == 1 ? "ATTIVO" : "spento")
                + "\nPermesso WRITE_SECURE_SETTINGS: " + (perm ? "concesso" : "NON concesso");
        status.setText(s);
        toggle.setText(adb == 1 ? "Spegni Debug USB" : "Accendi Debug USB");
        toggle.setEnabled(perm);
    }
}
