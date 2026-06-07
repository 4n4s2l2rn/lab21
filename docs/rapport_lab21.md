# Rapport — Lab 21 : Capteurs embarqués Android

**Étudiant :** ___________________________
**Date :** ___________________________
**Cours :** Programmation Mobile — Android avec Java
**Plateforme :** MLIAEdu

---

## 1. Environnement de développement

| Critère | Valeur |
|---|---|
| Android Studio version | |
| Version Java utilisée | |
| API min / API cible | 21 / 34 |
| Appareil de test | ☐ Émulateur  ☐ Appareil physique |
| Modèle appareil (si physique) | |

---

## 2. Capteurs disponibles sur mon appareil/émulateur

*(Compléter d'après l'écran SensorListActivity)*

| Nom | Type | Fabricant | Disponible |
|---|---|---|---|
| Accéléromètre | TYPE_ACCELEROMETER | | ☐ Oui ☐ Non |
| Gyroscope | TYPE_GYROSCOPE | | ☐ Oui ☐ Non |
| Magnétomètre | TYPE_MAGNETIC_FIELD | | ☐ Oui ☐ Non |
| Rotation vector | TYPE_ROTATION_VECTOR | | ☐ Oui ☐ Non |
| Proximité | TYPE_PROXIMITY | | ☐ Oui ☐ Non |
| Température | TYPE_AMBIENT_TEMPERATURE | | ☐ Oui ☐ Non |
| Humidité | TYPE_RELATIVE_HUMIDITY | | ☐ Oui ☐ Non |
| Step counter | TYPE_STEP_COUNTER | | ☐ Oui ☐ Non |

---

## 3. Bilan par partie

### Partie 2 — Liste des capteurs
- Nombre total de capteurs détectés : ______
- Observations sur les capteurs non disponibles :

```
[Réponse ici]
```

### Partie 3 — GraphView
- Avez-vous implémenté le filtre passe-bas ? ☐ Oui ☐ Non
- La mise à jour se fait-elle bien sur le thread principal ? ☐ Oui ☐ Non
- Problèmes rencontrés :

```
[Réponse ici]
```

### Partie 4 — Capteurs environnementaux
- Valeur de température obtenue : ______ °C
- Valeur d'humidité obtenue : ______ %
- Comportement du capteur de proximité (binaire ou graduel ?) :

```
[Réponse ici]
```

### Partie 5 — Mouvement
- Valeur d'accélération au repos (axe Z ≈ 9.81 m/s²) : ______
- Avez-vous observé la différence entre TYPE_ACCELEROMETER et TYPE_LINEAR_ACCELERATION ?

```
[Réponse ici]
```

### Partie 6 — Compteur de pas
- TYPE_STEP_COUNTER disponible ? ☐ Oui ☐ Non
- Distance estimée pour 10 pas : ______ m (attendu ≈ 7.8 m)
- Observation sur l'économie d'énergie (SENSOR_DELAY_NORMAL) :

```
[Réponse ici]
```

### Partie 7 — Boussole
- Avez-vous utilisé TYPE_ROTATION_VECTOR ou le fallback magnéto+accel ?
- L'animation de l'aiguille est-elle fluide ? ☐ Oui ☐ Non
- Direction pointée lors du test : ______

### Partie 8 — Reconnaissance d'activité
- Activités testées : ☐ Immobile ☐ Marche ☐ Course ☐ Véhicule
- Taux de bonne détection estimé : ______ %
- Cas de confusion observés :

```
[Réponse ici]
```

---

## 4. Gestion du cycle de vie

Répondez aux questions suivantes :

**Q1 : Pourquoi doit-on appeler `unregisterListener()` dans `onPause()` ?**

```
[Réponse ici]
```

**Q2 : Quelle est la différence entre SENSOR_DELAY_FASTEST et SENSOR_DELAY_NORMAL en termes de consommation ?**

```
[Réponse ici]
```

**Q3 : Que se passe-t-il si on oublie de `unregister` les capteurs ?**

```
[Réponse ici]
```

---

## 5. Difficultés rencontrées et solutions

| Difficulté | Solution apportée |
|---|---|
| | |
| | |
| | |

---

## 6. Captures d'écran

*(Insérer captures de chaque fragment)*

| Fragment | Capture |
|---|---|
| Environnement | *[capture]* |
| Mouvement + GraphView | *[capture]* |
| Boussole | *[capture]* |
| Activité + Pas | *[capture]* |
| Liste capteurs | *[capture]* |

---

## 7. Conclusion

*(Bilan personnel sur les apprentissages du lab)*

```
[Réponse ici — 5 à 10 lignes]
```

---

*MLIAEdu — Lab 21 — Rapport à déposer sur la plateforme*
