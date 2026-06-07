package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import java.util.ArrayDeque;
import java.util.Deque;

/**
 * Partie 8 — Reconnaissance simple d'activité physique
 *
 * Algorithme basé sur la variance de l'accélération linéaire dans une
 * fenêtre glissante. Pas de Machine Learning requis — règles déterministes.
 *
 * Activités reconnues :
 *  - IMMOBILE   : variance < 0.05 m²/s⁴
 *  - MARCHE     : variance [0.05 – 2.0] + fréquence ~1–2 Hz
 *  - COURSE     : variance [2.0 – 8.0]
 *  - VEHICULE   : faible variance mais déplacement continu détecté
 */
public class ActivityRecognitionManager implements SensorEventListener {

    // ─── Activités reconnues ──────────────────────────────────────────────

    public enum Activity {
        IMMOBILE("🧍 Immobile"),
        MARCHE("🚶 Marche"),
        COURSE("🏃 Course"),
        VEHICULE("🚗 Véhicule"),
        INCONNU("❓ Inconnu");

        public final String label;
        Activity(String label) { this.label = label; }
    }

    // ─── Callback ─────────────────────────────────────────────────────────

    public interface ActivityCallback {
        void onActivityChanged(Activity activity, float confidence, float variance);
    }

    // ─── Constantes / seuils ─────────────────────────────────────────────

    private static final int    WINDOW_SIZE          = 50;    // ~1 sec à 50Hz
    private static final float  THRESHOLD_STILL      = 0.05f;
    private static final float  THRESHOLD_WALK_MAX   = 3.0f;
    private static final float  THRESHOLD_RUN_MAX    = 10.0f;
    private static final long   MIN_NOTIFY_INTERVAL  = 500;   // ms entre notifications

    // ─── Champs ───────────────────────────────────────────────────────────

    private final SensorManager sensorManager;
    private final ActivityCallback callback;

    private Sensor sensorLinearAccel;
    private final Deque<Float> magnitudeWindow = new ArrayDeque<>();

    private Activity lastActivity = Activity.INCONNU;
    private long lastNotifyTime = 0;

    // Pour détecter rythme de pas (pic-counting)
    private int peakCount = 0;
    private float lastMagnitude = 0f;
    private boolean goingUp = true;
    private long windowStartTime = System.currentTimeMillis();

    // ─── Constructeur ─────────────────────────────────────────────────────

    public ActivityRecognitionManager(SensorManager sensorManager,
                                      ActivityCallback callback) {
        this.sensorManager = sensorManager;
        this.callback = callback;
        initSensors();
    }

    private void initSensors() {
        // TYPE_LINEAR_ACCELERATION = accél sans gravité (meilleur pour détecter mouvement)
        sensorLinearAccel = sensorManager.getDefaultSensor(Sensor.TYPE_LINEAR_ACCELERATION);
        if (sensorLinearAccel == null) {
            // Fallback : accéléromètre brut
            sensorLinearAccel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        }
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    public void register() {
        if (sensorLinearAccel != null)
            sensorManager.registerListener(
                this, sensorLinearAccel, SensorManager.SENSOR_DELAY_GAME);
    }

    public void unregister() {
        sensorManager.unregisterListener(this);
    }

    public boolean isAvailable() { return sensorLinearAccel != null; }

    // ─── SensorEventListener ─────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Magnitude du vecteur accélération
        float magnitude = (float) Math.sqrt(x * x + y * y + z * z);

        // Remplir la fenêtre glissante
        magnitudeWindow.addLast(magnitude);
        if (magnitudeWindow.size() > WINDOW_SIZE) {
            magnitudeWindow.pollFirst();
        }

        // Compter les pics (pour estimer la fréquence de pas)
        if (magnitude > lastMagnitude && goingUp) {
            // On monte encore
        } else if (magnitude < lastMagnitude && goingUp) {
            // On vient d'atteindre un pic
            if (lastMagnitude > 1.0f) peakCount++;
            goingUp = false;
        } else if (magnitude > lastMagnitude && !goingUp) {
            goingUp = true;
        }
        lastMagnitude = magnitude;

        // Analyser toutes les demi-secondes
        long now = System.currentTimeMillis();
        if (magnitudeWindow.size() >= WINDOW_SIZE &&
            now - lastNotifyTime >= MIN_NOTIFY_INTERVAL) {

            classifyActivity(now);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) { /* non utilisé */ }

    // ─── Classification ───────────────────────────────────────────────────

    private void classifyActivity(long now) {
        float variance   = computeVariance();
        float elapsed    = (now - windowStartTime) / 1000f; // secondes
        float stepFreq   = (elapsed > 0) ? peakCount / elapsed : 0f; // pics/sec

        Activity detected;
        float confidence;

        if (variance < THRESHOLD_STILL) {
            detected   = Activity.IMMOBILE;
            confidence = 0.95f - variance * 5f;

        } else if (variance < THRESHOLD_WALK_MAX) {
            // Marche : fréquence typique 1–2 pics/sec
            if (stepFreq >= 0.8f && stepFreq <= 2.5f) {
                detected   = Activity.MARCHE;
                confidence = 0.8f;
            } else if (stepFreq < 0.5f) {
                // Faible fréquence mais mouvement → véhicule ?
                detected   = Activity.VEHICULE;
                confidence = 0.6f;
            } else {
                detected   = Activity.MARCHE;
                confidence = 0.65f;
            }

        } else if (variance < THRESHOLD_RUN_MAX) {
            detected   = Activity.COURSE;
            confidence = 0.75f + Math.min(0.2f, (variance - THRESHOLD_WALK_MAX) / 20f);

        } else {
            // Très forte variance → course rapide ou choc
            detected   = Activity.COURSE;
            confidence = 0.7f;
        }

        // Notifier seulement si changement d'activité ou mise à jour périodique
        if (detected != lastActivity || now - lastNotifyTime >= 1000) {
            lastActivity = detected;
            lastNotifyTime = now;
            callback.onActivityChanged(detected, Math.min(1f, confidence), variance);
        }

        // Réinitialiser le compteur de pics toutes les 2 sec
        if (elapsed >= 2f) {
            peakCount = 0;
            windowStartTime = now;
        }
    }

    /** Calcule la variance de la fenêtre de magnitudes */
    private float computeVariance() {
        if (magnitudeWindow.isEmpty()) return 0f;

        float sum = 0f;
        for (float v : magnitudeWindow) sum += v;
        float mean = sum / magnitudeWindow.size();

        float varSum = 0f;
        for (float v : magnitudeWindow) varSum += (v - mean) * (v - mean);
        return varSum / magnitudeWindow.size();
    }
}
