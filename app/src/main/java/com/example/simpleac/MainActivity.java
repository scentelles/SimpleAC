package com.example.simpleac;

import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.Toast;
import android.widget.ToggleButton;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("SimpleAC_Prefs", Context.MODE_PRIVATE);
        boolean isAcOn = prefs.getBoolean("ac_power_on", false);

        ToggleButton toggleAc = findViewById(R.id.toggleAcButton);
        toggleAc.setChecked(isAcOn);

        toggleAc.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (buttonView.isPressed()) {
                boolean success = GreeIrSender.send(this, isChecked);
                if (success) {
                    prefs.edit().putBoolean("ac_power_on", isChecked).apply();
                    // Update widget if exists
                    Intent intent = new Intent(this, AcWidgetProvider.class);
                    intent.setAction(AppWidgetManager.ACTION_APPWIDGET_UPDATE);
                    int[] ids = AppWidgetManager.getInstance(getApplication())
                            .getAppWidgetIds(new ComponentName(getApplication(), AcWidgetProvider.class));
                    intent.putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, ids);
                    sendBroadcast(intent);
                } else {
                    Toast.makeText(this, "No IR Blaster detected on this device!", Toast.LENGTH_LONG).show();
                    buttonView.setChecked(!isChecked); // Revert UI
                }
            }
        });

        ImageView settingsButton = findViewById(R.id.settingsButton);
        settingsButton.setOnClickListener(v -> {
            Intent intent = new Intent(this, SettingsActivity.class);
            startActivity(intent);
        });
    }
}
