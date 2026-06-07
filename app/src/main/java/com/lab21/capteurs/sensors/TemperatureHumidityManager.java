package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

/**
 * Partie 4 — Température, Humidité, Proximité, Champ magnétique
 *
 * Gère l'écoute et le filtrage de 4 capteurs environnementaux.
 * Notifie l'UI via le callback EnvironmentCallback.
 */
public class TemperatureHumidityManager implements SensorEventListener {

    // ─── Callback vers l'UI ───────────────────────────────────────────────

    public interface EnvironmentCallback {
        void onTemperatureChanged(float celsius);
        void onHumidityChanged(float percent);
        void onProximityChanged(float cm, boolean isNear);
        void onMagneticFieldChanged(float x, float y, float z, float magnitude);
    }

    // ─── Champs ───────────────────────────────────────────────────────────

    private final SensorManager sensorManager;
    private final EnvironmentCallback callback;

    private Sensor sensorTemp;
    private Sensor sensorHumidity;
    private Sensor sensorProximity;
    private Sensor sensorMagnetic;

    // Filtre passe-bas pour le magnétomètre (réduction du bruit)
    private static final float ALPHA = 0.15f;
    private float[] filteredMag = {0f, 0f, 0f};

    // Seuil proximité (souvent binaire sur les appareils Android)
    private float proximityMaxRange = 5f;

    // ─── Constructeur ─────────────────────────────────────────────────────

    public TemperatureHumidityManager(SensorManager sensorManager,
                                      EnvironmentCallback callback) {
        this.sensorManager = sensorManager;
        this.callback = callback;
        initSensors();
    }

    private void initSensors() {
        sensorTemp      = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);
        sensorHumidity  = sensorManager.getDefaultSensor(Sensor.TYPE_RELATIVE_HUMIDITY);
        sensorProximity = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        sensorMagnetic  = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        if (sensorProximity != null) {
            proximityMaxRange = sensorProximity.getMaximumRange();
        }
    }

    // ─── Cycle de vie ─────────────────────────────────────────────────────

    public void register() {
        // SENSOR_DELAY_NORMAL (~200ms) suffisant pour données environnementales
        if (sensorTemp != null)
            sensorManager.registerListener(this, sensorTemp, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorHumidity != null)
            sensorManager.registerListener(this, sensorHumidity, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorProximity != null)
            sensorManager.registerListener(this, sensorProximity, SensorManager.SENSOR_DELAY_NORMAL);
        if (sensorMagnetic != null)
            sensorManager.registerListener(this, sensorMagnetic, SensorManager.SENSOR_DELAY_UI);
    }

    public void unregister() {
        sensorManager.unregisterListener(this);
    }

    // ─── Disponibilité des capteurs ───────────────────────────────────────

    public boolean isTemperatureAvailable()  { return sensorTemp != null; }
    public boolean isHumidityAvailable()     { return sensorHumidity != null; }
    public boolean isProximityAvailable()    { return sensorProximity != null; }
    public boolean isMagneticAvailable()     { return sensorMagnetic != null; }

    // ─── SensorEventListener ─────────────────────────────────────────────

    @Override
    public void onSensorChanged(SensorEvent event) {
        switch (event.sensor.getType()) {

            case Sensor.TYPE_AMBIENT_TEMPERATURE:
                // values[0] = température en degrés Celsius
                callback.onTemperatureChanged(event.values[0]);
                break;

            case Sensor.TYPE_RELATIVE_HUMIDITY:
                // values[0] = humidité relative en %
                callback.onHumidityChanged(event.values[0]);
                break;

            case Sensor.TYPE_PROXIMITY:
                // values[0] = distance en cm (souvent binaire : 0 = proche, max = loin)
                float dist   = event.values[0];
                boolean near = dist < proximityMaxRange;
                callback.onProximityChanged(dist, near);
                break;

            case Sensor.TYPE_MAGNETIC_FIELD:
                // values[0..2] = composantes X, Y, Z en µT (microteslas)
                // Filtrage passe-bas pour lisser le signal
                filteredMag[0] = ALPHA * event.values[0] + (1 - ALPHA) * filteredMag[0];
                filteredMag[1] = ALPHA * event.values[1] + (1 - ALPHA) * filteredMag[1];
                filteredMag[2] = ALPHA * event.values[2] + (1 - ALPHA) * filteredMag[2];

                float magnitude = (float) Math.sqrt(
                    filteredMag[0] * filteredMag[0] +
                    filteredMag[1] * filteredMag[1] +
                    filteredMag[2] * filteredMag[2]
                );
                callback.onMagneticFieldChanged(
                    filteredMag[0], filteredMag[1], filteredMag[2], magnitude);
                break;
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Peut être utilisé pour alerter l'utilisateur si précision = UNRELIABLE
    }
}
