package com.lab21.capteurs.utils;

import android.hardware.Sensor;
import android.hardware.SensorManager;

/**
 * Utilitaires communs pour les capteurs Android.
 */
public class SensorUtils {

    private SensorUtils() {}  // Classe utilitaire — pas d'instanciation

    /**
     * Retourne le nom lisible d'un type de capteur.
     */
    public static String getTypeName(int type) {
        switch (type) {
            case Sensor.TYPE_ACCELEROMETER:          return "Accéléromètre";
            case Sensor.TYPE_MAGNETIC_FIELD:         return "Champ magnétique";
            case Sensor.TYPE_GYROSCOPE:              return "Gyroscope";
            case Sensor.TYPE_LIGHT:                  return "Luminosité";
            case Sensor.TYPE_PRESSURE:               return "Pression (baromètre)";
            case Sensor.TYPE_PROXIMITY:              return "Proximité";
            case Sensor.TYPE_GRAVITY:                return "Gravité";
            case Sensor.TYPE_LINEAR_ACCELERATION:    return "Accélérat. linéaire";
            case Sensor.TYPE_ROTATION_VECTOR:        return "Vecteur de rotation";
            case Sensor.TYPE_RELATIVE_HUMIDITY:      return "Humidité relative";
            case Sensor.TYPE_AMBIENT_TEMPERATURE:    return "Température ambiante";
            case Sensor.TYPE_STEP_COUNTER:           return "Compteur de pas";
            case Sensor.TYPE_STEP_DETECTOR:          return "Détecteur de pas";
            case Sensor.TYPE_GAME_ROTATION_VECTOR:   return "Rotation (jeu)";
            case Sensor.TYPE_GEOMAGNETIC_ROTATION_VECTOR: return "Rotation géomagnétique";
            case Sensor.TYPE_HEART_RATE:             return "Fréquence cardiaque";
            default:                                  return "Capteur type " + type;
        }
    }

    /**
     * Retourne l'unité physique associée au type de capteur.
     */
    public static String getUnit(int type) {
        switch (type) {
            case Sensor.TYPE_ACCELEROMETER:
            case Sensor.TYPE_GRAVITY:
            case Sensor.TYPE_LINEAR_ACCELERATION: return "m/s²";
            case Sensor.TYPE_GYROSCOPE:           return "rad/s";
            case Sensor.TYPE_MAGNETIC_FIELD:      return "µT";
            case Sensor.TYPE_LIGHT:               return "lx";
            case Sensor.TYPE_PRESSURE:            return "hPa";
            case Sensor.TYPE_PROXIMITY:           return "cm";
            case Sensor.TYPE_RELATIVE_HUMIDITY:   return "%";
            case Sensor.TYPE_AMBIENT_TEMPERATURE: return "°C";
            case Sensor.TYPE_HEART_RATE:          return "bpm";
            default:                               return "";
        }
    }

    /**
     * Retourne le libellé de précision Android.
     */
    public static String getAccuracyLabel(int accuracy) {
        switch (accuracy) {
            case SensorManager.SENSOR_STATUS_ACCURACY_HIGH:   return "Haute";
            case SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM: return "Moyenne";
            case SensorManager.SENSOR_STATUS_ACCURACY_LOW:    return "Faible";
            case SensorManager.SENSOR_STATUS_UNRELIABLE:      return "Non fiable";
            default:                                           return "Inconnue";
        }
    }

    /**
     * Calcule la magnitude d'un vecteur 3D.
     */
    public static float magnitude(float x, float y, float z) {
        return (float) Math.sqrt(x * x + y * y + z * z);
    }

    /**
     * Filtre passe-bas simple — réduit le bruit des capteurs.
     * @param current  nouvelle valeur brute
     * @param previous valeur filtrée précédente
     * @param alpha    coefficient (0 = très filtré, 1 = pas de filtre)
     */
    public static float lowPassFilter(float current, float previous, float alpha) {
        return alpha * current + (1f - alpha) * previous;
    }

    /**
     * Applique un filtre passe-bas sur un tableau de valeurs (in-place).
     */
    public static void lowPassFilter(float[] input, float[] output, float alpha) {
        for (int i = 0; i < input.length; i++) {
            output[i] = lowPassFilter(input[i], output[i], alpha);
        }
    }
}
