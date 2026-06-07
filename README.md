# Lab 21 — Capteurs embarqués Android
**Cours : Programmation Mobile — Android avec Java**
**Plateforme : MLIAEdu**

---

## 📋 Vue d'ensemble

Ce lab explore l'API **Android Sensor Framework** pour accéder aux capteurs physiques et virtuels d'un appareil Android. Vous construirez une application complète qui lit, affiche et visualise des données de capteurs en temps réel.

---

## 🎯 Objectif général

Développer une application Android en Java capable de :
- Détecter et lister les capteurs disponibles sur l'appareil
- Afficher des données en temps réel avec un graphe animé
- Gérer les capteurs : température, humidité, proximité, champ magnétique, accéléromètre, gyroscope, gravité
- Implémenter un compteur de pas avec économie d'énergie
- Afficher une boussole numérique
- Effectuer une reconnaissance simple d'activité

---

## 🧠 Compétences visées

| Compétence | Description |
|---|---|
| `SensorManager` | Initialisation et gestion du gestionnaire de capteurs |
| `SensorEventListener` | Écoute des événements de capteurs |
| `Canvas / Paint` | Dessin d'un graphe temps réel |
| `TYPE_STEP_COUNTER` | Compteur de pas matériel |
| `TYPE_ROTATION_VECTOR` | Calcul de la boussole |
| `SENSOR_DELAY_*` | Gestion de la fréquence d'échantillonnage |
| Architecture Fragments | Organisation modulaire de l'UI |

---

## 📁 Structure du projet

```
Lab21_CapteurAndroid/
├── README.md
├── app/
│   └── src/
│       └── main/
│           ├── AndroidManifest.xml
│           ├── java/com/lab21/capteurs/
│           │   ├── MainActivity.java              ← Partie 9 : Intégration finale
│           │   ├── sensors/
│           │   │   ├── SensorListActivity.java    ← Partie 2
│           │   │   ├── TemperatureHumidityManager.java  ← Partie 4
│           │   │   ├── MotionSensorManager.java   ← Partie 5
│           │   │   ├── StepCounterManager.java    ← Partie 6
│           │   │   ├── CompassManager.java        ← Partie 7
│           │   │   └── ActivityRecognitionManager.java  ← Partie 8
│           │   ├── ui/
│           │   │   ├── GraphView.java             ← Partie 3
│           │   │   └── CompassView.java           ← Partie 7
│           │   └── utils/
│           │       └── SensorUtils.java
│           └── res/
│               ├── layout/
│               │   ├── activity_main.xml
│               │   ├── activity_sensor_list.xml
│               │   ├── fragment_motion.xml
│               │   ├── fragment_environment.xml
│               │   ├── fragment_compass.xml
│               │   └── item_sensor.xml
│               ├── values/
│               │   ├── strings.xml
│               │   └── colors.xml
│               └── menu/
│                   └── main_menu.xml
└── docs/
    └── rapport_lab21.md
```

---

## ⚙️ Prérequis

- Android Studio Hedgehog (2023.1+) ou supérieur
- SDK Android minimum : **API 21 (Android 5.0)**
- SDK cible : **API 34 (Android 14)**
- Java 8+
- Émulateur ou appareil physique (recommandé pour les capteurs réels)

---

## 🔧 Installation & Configuration

### 1. Cloner / ouvrir le projet
```bash
# Ouvrir dans Android Studio :
File > Open > Lab21_CapteurAndroid
```

### 2. Synchroniser Gradle
```
Build > Sync Project with Gradle Files
```

### 3. Permissions dans `AndroidManifest.xml`
```xml
<uses-permission android:name="android.permission.ACTIVITY_RECOGNITION"/>
<uses-feature android:name="android.hardware.sensor.accelerometer" android:required="false"/>
<uses-feature android:name="android.hardware.sensor.gyroscope" android:required="false"/>
<uses-feature android:name="android.hardware.sensor.stepcounter" android:required="false"/>
```

---

## 🚀 Déroulement des parties

### Partie 1 — Préparation du projet
- Créer un projet Android vide avec Java
- Configurer `build.gradle` (minSdk 21, targetSdk 34)
- Ajouter les dépendances : ViewPager2, Material Design
- Initialiser `SensorManager` dans `MainActivity`

### Partie 2 — Affichage des capteurs disponibles
- Récupérer la liste via `sensorManager.getSensorList(Sensor.TYPE_ALL)`
- Afficher dans un `RecyclerView` : nom, type, fabricant, résolution, plage
- Différencier capteurs matériels vs virtuels avec des badges colorés

### Partie 3 — Création d'un graphe simple
- Créer `GraphView` (extends `View`)
- Méthode `addValue(float val)` → file circulaire
- `onDraw()` : tracer les axes, la courbe avec `Path`, `Paint`, `Canvas`
- Couleur et animation fluide à 60 fps via `invalidate()`

### Partie 4 — Température, humidité, proximité et champ magnétique
- `TYPE_AMBIENT_TEMPERATURE` → affichage °C
- `TYPE_RELATIVE_HUMIDITY` → pourcentage
- `TYPE_PROXIMITY` → distance cm ou binaire (proche/loin)
- `TYPE_MAGNETIC_FIELD` → vecteur (X, Y, Z) en µT

### Partie 5 — Accéléromètre, gravité et gyroscope
- `TYPE_ACCELEROMETER` → axes X, Y, Z en m/s²
- `TYPE_GRAVITY` → composante gravité
- `TYPE_GYROSCOPE` → vitesse angulaire en rad/s
- Filtrage passe-bas : `filtered = alpha * current + (1-alpha) * previous`

### Partie 6 — Compteur de pas et économie d'énergie
- `TYPE_STEP_COUNTER` (absolu) vs `TYPE_STEP_DETECTOR` (événement)
- Utiliser `SENSOR_DELAY_NORMAL` pour économiser la batterie
- Afficher les pas + distance estimée (pas × 0.78 m)
- Gérer `onPause/onResume` pour unregister/register

### Partie 7 — Boussole numérique
- `TYPE_ROTATION_VECTOR` → `SensorManager.getRotationMatrixFromVector()`
- `SensorManager.getOrientation()` → azimuth → degrés
- Vue `CompassView` personnalisée avec `Canvas.rotate()`
- Affichage de la direction : N, NE, E, SE, S, SW, W, NW

### Partie 8 — Reconnaissance simple d'activité
- Combiner accéléromètre + gyroscope
- Algorithme basé sur la variance des accélérations :
  - Immobile : variance < seuil_bas
  - Marche : variance moyenne + fréquence ~2 Hz
  - Course : variance haute + fréquence > 3 Hz
  - Véhicule : faible variance + magnétomètre stable

### Partie 9 — Intégration finale dans MainActivity
- `BottomNavigationView` + `ViewPager2` avec 4 fragments :
  - Environnement (temp, humidité, proximité)
  - Mouvement (accéléro, gyro, gravité)
  - Boussole
  - Activité + Pas
- Gestion du cycle de vie : `onResume()` / `onPause()`

### Partie 10 — Tests et validation
- Test sur émulateur : Virtual Sensors panel dans Android Studio
- Test sur appareil physique
- Vérifier : mise à jour UI sur thread principal (`runOnUiThread`)
- Vérifier : unregister correct pour éviter les fuites mémoire

---

## 📱 Test avec l'émulateur Android

Dans Android Studio :
```
Tools > Device Manager > Créer un émulateur API 34
Lancer l'émulateur > onglet "Virtual Sensors" dans Extended Controls
```

Simuler :
- Accéléromètre : bouger les curseurs X/Y/Z
- GPS + magnétomètre : onglet "Location"
- Température/Humidité : non supportés en émulateur → prévoir `null` check

---

## ⚠️ Points d'attention

```java
// Toujours vérifier si le capteur existe avant de l'utiliser
Sensor sensor = sensorManager.getDefaultSensor(Sensor.TYPE_AMBIENT_TEMPERATURE);
if (sensor == null) {
    tvTemperature.setText("Capteur non disponible");
    return;
}

// Toujours unregister dans onPause pour économiser la batterie
@Override
protected void onPause() {
    super.onPause();
    sensorManager.unregisterListener(this);
}
```

---

## 📊 Barème de validation

| Critère | Points |
|---|---|
| Liste des capteurs affichée | 10 |
| GraphView fonctionnel | 15 |
| Capteurs env. (temp/hum/prox/mag) | 15 |
| Mouvement (accéléro/gyro/gravité) | 15 |
| Compteur de pas | 10 |
| Boussole numérique | 15 |
| Reconnaissance d'activité | 10 |
| Intégration + cycle de vie correct | 10 |
| **Total** | **100** |

---

## 📝 Rapport à rendre

Voir `docs/rapport_lab21.md` pour le template de rapport à compléter.

---

*MLIAEdu — Programmation Mobile Android avec Java — Lab 21*
