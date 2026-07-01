package com.example.simpleac;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.ConsumerIrManager;
import android.util.Log;

public class GreeIrSender {
    private static final String TAG = "GreeIrSender";
    private static final int CARRIER_FREQ = 38000; // 38kHz

    public static boolean send(Context context, boolean turnOn) {
        SharedPreferences prefs = context.getSharedPreferences("SimpleAC_Prefs", Context.MODE_PRIVATE);
        String modelId = prefs.getString("ac_model_id", "1180");
        String mode = prefs.getString("ac_mode", "cool");
        int temp = prefs.getInt("ac_temp", 22);

        return sendInternal(context, modelId, turnOn ? mode : "off", temp);
    }

    public static boolean sendTest(Context context, String modelId, String mode, int temp, boolean turnOn) {
        return sendInternal(context, modelId, turnOn ? mode : "off", temp);
    }

    private static boolean sendInternal(Context context, String modelId, String mode, int temp) {
        int[] pattern = GreeIrCodes.getCode(modelId, mode, temp);
        if (pattern == null) {
            Log.e(TAG, "No IR pattern found for " + modelId + "_" + mode + "_" + temp);
            return false;
        }

        Log.i(TAG, "Sent IR command: " + modelId + " " + mode + " " + temp + "C");

        ConsumerIrManager irManager = (ConsumerIrManager) context.getSystemService(Context.CONSUMER_IR_SERVICE);
        if (irManager == null || !irManager.hasIrEmitter()) {
            Log.e(TAG, "No IR emitter found on this device. (Simulation only)");
        } else {
            irManager.transmit(CARRIER_FREQ, pattern);
        }
        
        return true;
    }
}
