package com.example.simpleac;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import java.util.ArrayList;
import java.util.List;

public class SettingsActivity extends AppCompatActivity {

    private Spinner modelSpinner;
    private Spinner modeSpinner;
    private Spinner tempSpinner;
    
    private boolean testIsOn = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        modelSpinner = findViewById(R.id.modelSpinner);
        modeSpinner = findViewById(R.id.modeSpinner);
        tempSpinner = findViewById(R.id.tempSpinner);
        
        Button testButton = findViewById(R.id.testButton);
        Button saveButton = findViewById(R.id.saveButton);

        // Populate Models
        String[] models = {"1180", "1181", "1182", "1184", "1185", "1186"};
        ArrayAdapter<String> modelAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, models);
        modelAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modelSpinner.setAdapter(modelAdapter);

        // Populate Modes
        String[] modes = {"cool", "heat", "auto", "dry", "fan"};
        ArrayAdapter<String> modeAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, modes);
        modeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        modeSpinner.setAdapter(modeAdapter);

        // Populate Temperatures
        List<Integer> temps = new ArrayList<>();
        for (int i = 18; i <= 30; i++) temps.add(i);
        ArrayAdapter<Integer> tempAdapter = new ArrayAdapter<>(this, R.layout.spinner_item, temps);
        tempAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        tempSpinner.setAdapter(tempAdapter);

        // Load current
        SharedPreferences prefs = getSharedPreferences("SimpleAC_Prefs", Context.MODE_PRIVATE);
        String currentModel = prefs.getString("ac_model_id", "1180");
        String currentMode = prefs.getString("ac_mode", "cool");
        int currentTemp = prefs.getInt("ac_temp", 22);

        for (int i = 0; i < models.length; i++) {
            if (models[i].equals(currentModel)) {
                modelSpinner.setSelection(i);
                break;
            }
        }
        
        for (int i = 0; i < modes.length; i++) {
            if (modes[i].equals(currentMode)) {
                modeSpinner.setSelection(i);
                break;
            }
        }
        
        if (currentTemp >= 18 && currentTemp <= 30) {
            tempSpinner.setSelection(currentTemp - 18);
        }

        testButton.setOnClickListener(v -> {
            String selectedModel = modelSpinner.getSelectedItem().toString();
            String selectedMode = modeSpinner.getSelectedItem().toString();
            int selectedTemp = (Integer) tempSpinner.getSelectedItem();
            
            testIsOn = !testIsOn; // Toggle between on and off signals for testing
            
            boolean success = GreeIrSender.sendTest(this, selectedModel, selectedMode, selectedTemp, testIsOn);
            if (success) {
                Toast.makeText(this, "Test Signal Sent: " + (testIsOn ? "ON" : "OFF"), Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "Failed to send test signal", Toast.LENGTH_SHORT).show();
            }
        });

        saveButton.setOnClickListener(v -> {
            prefs.edit()
                 .putString("ac_model_id", modelSpinner.getSelectedItem().toString())
                 .putString("ac_mode", modeSpinner.getSelectedItem().toString())
                 .putInt("ac_temp", (Integer) tempSpinner.getSelectedItem())
                 .apply();
            finish();
        });
    }
}
