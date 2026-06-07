package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Partie 6 — Compteur de pas et économie d'énergie
 *
 * Utilise TYPE_STEP_COUNTER (valeur absolue depuis le démarrage du device)
 * et TYPE_STEP_DETECTOR (événement à chaque pas).
 *
 * Stratégie d'économie d'énergie :
 *  - SENSOR_DELAY_NORMAL (200ms) au lieu de SENSOR_DELAY_FASTEST
 *  - Unregister dans onPause, register dans onResume
 *  - Utiliser STEP_COUNTER (HW) plutôt que compter via l'accéléromètre (CPU)
 */
public class StepCounterManager implements SensorEventListener {

    // ─── Callback ─────────────────────────────────────────────────────────

    public interface StepCallback {
        void onStepCountUpdated(long totalSteps, long sessionSteps, float distanceMeters);
        void onStepDetected();   // Chaque pas individuel (TYPE_STEP_DETECTOR)
    }

    // ─── Constantes ───────────────────────────────────────────────────────

    private static final float STEP_LENGTH_METERS = 0.78f;  // longueur de pas moyenne

    // ─── Champs ───────────────────────────────────────────────────────────

    private final SensorManager sensorManager;
    private final StepCallback callback;

    private Sensor sensorStepCounter;
    private Sensor sensorStepDetector;

    private long initialStepCount = -1;   // premier relevé de la session
    private long sessionSteps     = 0;    // pas depuis l'ouverture de l'app

    // ─── Constructeur ─────────────────────────────────────────────────────

    public StepCounterManager(SensorManager sensorManager, StepCallback callback) {
        this.sensorManager = sensorManager;
        this.callback = callback;
        initSensors();
    }

    private void initSensors() {
        // TYPE_STEP_COUNTER : capteur matériel, très économe, valeur cumulée absolue
        sensorStepCounter  = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);
        // TYPE_STEP_DETECTOR : émet un événement (1.0) à chaque pas
        sensorStepDetector = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_DETECTOR);
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    public void register() {
        // SENSOR_DELAY_NORMAL est SUFFISANT pour le compteur de pas
        // (économise beaucoup de batterie vs SENSOR_DELAY_FASTEST)
        if (sensorStepCounter != null)
            sensorManager.registerListener(
                this, sensorStepCounter, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorStepDetector != null)
            sensorManager.registerListener(
                this, sensorStepDetector, SensorManager.SENSOR_DELAY_NORMAL);
    }

    public void unregister() {
        // Toujours appeler dans onPause() !
        sensorManager.unregisterListener(this);
    }

    /** Remet le compteur de session à zéro */
    public void resetSession() {
        initialStepCount = -1;
        sessionSteps = 0;
    }

    public boolean isStepCounterAvailable()  { return sensorStepCounter != null; }
    public boolean isStepDetectorAvailable() { return sensorStepDetector != null; }
    public long getSessionSteps()            { return sessionSteps; }

    // ─── SensorEventListener ─────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {

            case Sensor.TYPE_STEP_COUNTER:
                long totalStepsDevice = (long) event.values[0];

                // Premier appel : initialiser le point de départ de la session
                if (initialStepCount < 0) {
                    initialStepCount = totalStepsDevice;
                }

                sessionSteps = totalStepsDevice - initialStepCount;
                float distance = sessionSteps * STEP_LENGTH_METERS;

                callback.onStepCountUpdated(totalStepsDevice, sessionSteps, distance);
                break;

            case Sensor.TYPE_STEP_DETECTOR:
                // values[0] == 1.0f signifie qu'un pas a été détecté
                if (event.values[0] == 1.0f) {
                    callback.onStepDetected();
                }
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* non utilisé */ }
}
