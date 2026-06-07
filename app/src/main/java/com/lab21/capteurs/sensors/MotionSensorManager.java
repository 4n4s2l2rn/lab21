package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Partie 5 — Accéléromètre, Gravité et Gyroscope
 *
 * Écoute les 3 capteurs de mouvement et applique un filtre passe-bas
 * pour séparer l'accélération linéaire de la gravité.
 */
public class MotionSensorManager implements SensorEventListener {

    // ─── Callback ─────────────────────────────────────────────────────────

    public interface MotionCallback {
        /** Accélération brute (gravité incluse) en m/s² */
        void onAccelerometerChanged(float x, float y, float z);

        /** Composante gravitationnelle en m/s² */
        void onGravityChanged(float x, float y, float z);

        /** Vitesse angulaire en rad/s */
        void onGyroscopeChanged(float x, float y, float z);

        /** Accélération linéaire (gravité retirée) en m/s² */
        void onLinearAccelChanged(float x, float y, float z);
    }

    // ─── Constantes ───────────────────────────────────────────────────────

    // Coefficient du filtre passe-bas (0 = très filtré, 1 = pas de filtrage)
    private static final float ALPHA_LOW_PASS  = 0.1f;
    private static final float ALPHA_HIGH_PASS = 1f - ALPHA_LOW_PASS;

    // ─── Champs ───────────────────────────────────────────────────────────

    private final SensorManager sensorManager;
    private final MotionCallback callback;

    private Sensor sensorAccel;
    private Sensor sensorGravity;
    private Sensor sensorGyro;
    private Sensor sensorLinearAccel;

    // Gravité filtrée manuellement si TYPE_GRAVITY indisponible
    private float[] gravityFiltered = {0f, 0f, SensorManager.GRAVITY_EARTH};

    // ─── Constructeur ─────────────────────────────────────────────────────

    public MotionSensorManager(SensorManager sensorManager, MotionCallback callback) {
        this.sensorManager = sensorManager;
        this.callback = callback;
        initSensors();
    }

    private void initSensors() {
        sensorAccel       = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        sensorGravity     = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY);
        sensorGyro        = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE);
        sensorLinearAccel = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    public void register() {
        // SENSOR_DELAY_GAME (~20ms) pour une réactivité fluide dans le graphe
        if (sensorAccel != null)
            sensorManager.registerListener(this, sensorAccel, SensorManager.SENSOR_DELAY_GAME);
        if (sensorGravity != null)
            sensorManager.registerListener(this, sensorGravity, SensorManager.SENSOR_DELAY_GAME);
        if (sensorGyro != null)
            sensorManager.registerListener(this, sensorGyro, SensorManager.SENSOR_DELAY_GAME);
        if (sensorLinearAccel != null)
            sensorManager.registerListener(this, sensorLinearAccel, SensorManager.SENSOR_DELAY_GAME);
    }

    public void unregister() {
        sensorManager.unregisterListener(this);
    }

    // ─── Disponibilité ────────────────────────────────────────────────────

    public boolean isAccelAvailable()  { return sensorAccel != null; }
    public boolean isGravityAvailable(){ return sensorGravity != null; }
    public boolean isGyroAvailable()   { return sensorGyro != null; }

    // ─── SensorEventListener ─────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {

            case Sensor.TYPE_ACCELEROMETER:
                float ax = event.values[0];
                float ay = event.values[1];
                float az = event.values[2];

                callback.onAccelerometerChanged(ax, ay, az);

                // Si TYPE_GRAVITY indisponible, on le calcule par filtre passe-bas
                if (sensorGravity == null) {
                    gravityFiltered[0] = ALPHA_LOW_PASS * ax + ALPHA_HIGH_PASS * gravityFiltered[0];
                    gravityFiltered[1] = ALPHA_LOW_PASS * ay + ALPHA_HIGH_PASS * gravityFiltered[1];
                    gravityFiltered[2] = ALPHA_LOW_PASS * az + ALPHA_HIGH_PASS * gravityFiltered[2];
                    callback.onGravityChanged(
                        gravityFiltered[0], gravityFiltered[1], gravityFiltered[2]);

                    // Accélération linéaire = accél brute - gravité
                    if (sensorLinearAccel == null) {
                        callback.onLinearAccelChanged(
                            ax - gravityFiltered[0],
                            ay - gravityFiltered[1],
                            az - gravityFiltered[2]);
                    }
                }
                break;

            case Sensor.TYPE_GRAVITY:
                callback.onGravityChanged(
                    event.values[0], event.values[1], event.values[2]);
                break;

            case Sensor.TYPE_GYROSCOPE:
                // Unités : rad/s. Conversion en °/s si nécessaire : val * (180/Math.PI)
                callback.onGyroscopeChanged(
                    event.values[0], event.values[1], event.values[2]);
                break;

            case Sensor.TYPE_LINEAR_ACCELERATION:
                callback.onLinearAccelChanged(
                    event.values[0], event.values[1], event.values[2]);
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* non utilisé */ }
}
