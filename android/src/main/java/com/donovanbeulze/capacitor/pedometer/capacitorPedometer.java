package com.donovanbeulze.capacitor.pedometer;

import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import com.getcapacitor.JSObject;
import com.getcapacitor.Logger;

public class capacitorPedometer implements SensorEventListener {

    private static final String TAG = "CapacitorPedometer";

    private Context context;
    private capacitorPedometerPlugin plugin;
    private SensorManager sensorManager;
    private Sensor stepCounterSensor;
    private boolean isListening = false;
    private int initialStepCount = -1;
    private int currentSteps = 0;

    public capacitorPedometer(Context context, capacitorPedometerPlugin plugin) {
        this.context = context;
        this.plugin = plugin;
        this.sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        this.stepCounterSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
    }

    public boolean isAvailable() {
        boolean hasFeature = context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_SENSOR_STEP_COUNTER);
        boolean hasSensor = stepCounterSensor != null;
        return hasFeature && hasSensor;
    }

    public void startListening() {
        if (stepCounterSensor != null && !isListening) {
            sensorManager.registerListener(this, stepCounterSensor, SensorManager.SENSOR_DELAY_NORMAL);
            isListening = true;
            Logger.info(TAG, "Started listening to step counter");
        }
    }

    public void stopListening() {
        if (isListening) {
            sensorManager.unregisterListener(this);
            isListening = false;
            initialStepCount = -1;
            currentSteps = 0;
            Logger.info(TAG, "Stopped listening to step counter");
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_STEP_COUNTER) {
            int totalSteps = (int) event.values[0];

            if (initialStepCount == -1) {
                initialStepCount = totalSteps;
            }

            currentSteps = totalSteps - initialStepCount;

            JSObject data = new JSObject();
            data.put("steps", currentSteps);
            data.put("distance", currentSteps * 0.762); // Approximate: 1 step ≈ 0.762 meters
            data.put("floorsAscended", 0); // Not available from TYPE_STEP_COUNTER
            data.put("floorsDescended", 0); // Not available from TYPE_STEP_COUNTER
            data.put("timestamp", System.currentTimeMillis());

            plugin.notifyMeasurement(data);

            Logger.debug(TAG, "Steps: " + currentSteps);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        Logger.debug(TAG, "Sensor accuracy changed: " + accuracy);
    }
}
