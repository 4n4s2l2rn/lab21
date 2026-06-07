package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Partie 7 — Boussole numérique
 *
 * Combine TYPE_ROTATION_VECTOR (ou magnétomètre + accéléromètre)
 * pour calculer l'azimuth (angle par rapport au Nord magnétique).
 *
 * Méthode recommandée : TYPE_ROTATION_VECTOR
 *  → getRotationMatrixFromVector() → getOrientation() → azimuth en radians
 */
public class CompassManager implements SensorEventListener {

    // ─── Callback ─────────────────────────────────────────────────────────

    public interface CompassCallback {
        /**
         * @param azimuthDegrees angle en degrés (0 = Nord, 90 = Est, 180 = Sud, 270 = Ouest)
         * @param direction      chaîne : "N", "NE", "E", "SE", "S", "SW", "W", "NW"
         */
        void onCompassChanged(float azimuthDegrees, String direction);
    }

    // ─── Constantes ───────────────────────────────────────────────────────

    private static final float ALPHA = 0.05f; // filtrage fort pour aiguille stable

    private static final String[] DIRECTIONS = {
        "N", "NE", "E", "SE", "S", "SW", "W", "NW"
    };

    // ─── Champs ───────────────────────────────────────────────────────────

    private final SensorManager sensorManager;
    private final CompassCallback callback;

    // Approche 1 : capteur de rotation (préféré)
    private Sensor sensorRotation;

    // Approche 2 : magnétomètre + accéléromètre (fallback)
    private Sensor sensorMagnetic;
    private Sensor sensorAccel;
    private float[] magValues   = new float[3];
    private float[] accelValues = new float[3];
    private boolean hasMag   = false;
    private boolean hasAccel = false;

    // État courant
    private float currentAzimuth = 0f;

    // ─── Constructeur ─────────────────────────────────────────────────────

    public CompassManager(SensorManager sensorManager, CompassCallback callback) {
        this.sensorManager = sensorManager;
        this.callback = callback;
        initSensors();
    }

    private void initSensors() {
        sensorRotation = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        if (sensorRotation == null) {
            // Fallback sur magnétomètre + accéléromètre
            sensorMagnetic = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);
            sensorAccel    = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    public void register() {
        if (sensorRotation != null) {
            sensorManager.registerListener(
                this, sensorRotation, SensorManager.SENSOR_DELAY_UI);
        } else {
            if (sensorMagnetic != null)
                sensorManager.registerListener(
                    this, sensorMagnetic, SensorManager.SENSOR_DELAY_UI);
            if (sensorAccel != null)
                sensorManager.registerListener(
                    this, sensorAccel, SensorManager.SENSOR_DELAY_UI);
        }
    }

    public void unregister() {
        sensorManager.unregisterListener(this);
    }

    public boolean isAvailable() {
        return sensorRotation != null
            || (sensorMagnetic != null && sensorAccel != null);
    }

    // ─── SensorEventListener ─────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        float azimuthRad;

        if (event.sensor.getType() == Sensor.TYPE_ROTATION_VECTOR) {
            // ── Approche 1 : TYPE_ROTATION_VECTOR ──────────────────────────
            float[] rotMatrix = new float[9];
            float[] orientation = new float[3];

            SensorManager.getRotationMatrixFromVector(rotMatrix, event.values);
            SensorManager.getOrientation(rotMatrix, orientation);
            azimuthRad = orientation[0];  // orientation[0] = azimuth (rotation autour de Z)

        } else {
            // ── Approche 2 : magnétomètre + accéléromètre ──────────────────
            if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
                magValues = event.values.clone();
                hasMag = true;
            } else if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
                accelValues = event.values.clone();
                hasAccel = true;
            }

            if (!hasMag || !hasAccel) return;

            float[] rotMatrix = new float[9];
            float[] incMatrix = new float[9];

            boolean success = SensorManager.getRotationMatrix(
                rotMatrix, incMatrix, accelValues, magValues);
            if (!success) return;

            float[] orientation = new float[3];
            SensorManager.getOrientation(rotMatrix, orientation);
            azimuthRad = orientation[0];
        }

        // Convertir en degrés [0, 360[
        float azimuthDeg = (float) Math.toDegrees(azimuthRad);
        if (azimuthDeg < 0) azimuthDeg += 360f;

        // Filtre passe-bas pour éviter les tremblements de l'aiguille
        currentAzimuth = currentAzimuth + ALPHA * (azimuthDeg - currentAzimuth);

        // Normaliser dans [0, 360[
        if (currentAzimuth < 0)   currentAzimuth += 360f;
        if (currentAzimuth >= 360) currentAzimuth -= 360f;

        callback.onCompassChanged(currentAzimuth, getDirectionLabel(currentAzimuth));
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* non utilisé */ }

    // ─── Utilitaire ───────────────────────────────────────────────────────

    /**
     * Convertit un azimuth en étiquette de direction cardinale.
     * Divise le cercle en 8 secteurs de 45° chacun.
     */
    private String getDirectionLabel(float azimuth) {
        int index = (int) ((azimuth + 22.5f) / 45f) % 8;
        return DIRECTIONS[index];
    }

    public float getCurrentAzimuth() { return currentAzimuth; }
}
