package com.lab21.capteurs;

import android.content.Intent;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import androidx.appcompat.app.AppCompatActivity;
import androidx.viewpager2.widget.ViewPager2;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.snackbar.Snackbar;
import com.lab21.capteurs.sensors.SensorListActivity;

/**
 * Partie 9 — Intégration finale
 *
 * MainActivity orchestre 4 fragments via ViewPager2 + BottomNavigationView :
 *  - Environnement : température, humidité, proximité, champ magnétique
 *  - Mouvement     : accéléromètre, gyroscope, gravité
 *  - Boussole      : direction magnétique animée
 *  - Activité      : reconnaissance d'activité + compteur de pas
 */
public class MainActivity extends AppCompatActivity {

    private SensorManager sensorManager;
    private ViewPager2 viewPager;
    private BottomNavigationView bottomNav;
    private MainPagerAdapter pagerAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialisation du SensorManager — Partie 1
        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);

        initViews();
        setupNavigation();
        checkSensorAvailability();
    }

    // ─── Initialisation des vues ───────────────────────────────────────────

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        bottomNav = findViewById(R.id.bottomNav);

        // Désactiver le swipe pour éviter les conflits avec les graphes
        viewPager.setUserInputEnabled(false);

        pagerAdapter = new MainPagerAdapter(this);
        viewPager.setAdapter(pagerAdapter);
    }

    // ─── Navigation BottomNav ↔ ViewPager ─────────────────────────────────

    private void setupNavigation() {
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_environment) {
                viewPager.setCurrentItem(0, false);
            } else if (id == R.id.nav_motion) {
                viewPager.setCurrentItem(1, false);
            } else if (id == R.id.nav_compass) {
                viewPager.setCurrentItem(2, false);
            } else if (id == R.id.nav_activity) {
                viewPager.setCurrentItem(3, false);
            }
            return true;
        });

        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                switch (position) {
                    case 0: bottomNav.setSelectedItemId(R.id.nav_environment); break;
                    case 1: bottomNav.setSelectedItemId(R.id.nav_motion);      break;
                    case 2: bottomNav.setSelectedItemId(R.id.nav_compass);     break;
                    case 3: bottomNav.setSelectedItemId(R.id.nav_activity);    break;
                }
            }
        });
    }

    // ─── Vérification disponibilité capteurs ──────────────────────────────

    private void checkSensorAvailability() {
        StringBuilder missing = new StringBuilder();

        int[] importantSensors = {
            Sensor.TYPE_ACCELEROMETER,
            Sensor.TYPE_GYROSCOPE,
            Sensor.TYPE_MAGNETIC_FIELD,
            Sensor.TYPE_ROTATION_VECTOR
        };

        String[] names = {"Accéléromètre", "Gyroscope", "Magnétomètre", "Vecteur de rotation"};

        for (int i = 0; i < importantSensors.length; i++) {
            if (sensorManager.getDefaultSensor(importantSensors[i]) == null) {
                if (missing.length() > 0) missing.append(", ");
                missing.append(names[i]);
            }
        }

        if (missing.length() > 0) {
            Snackbar.make(
                viewPager,
                "Capteurs non disponibles : " + missing,
                Snackbar.LENGTH_LONG
            ).show();
        }
    }

    // ─── Menu ──────────────────────────────────────────────────────────────

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == R.id.menu_sensor_list) {
            startActivity(new Intent(this, SensorListActivity.class));
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    // ─── Cycle de vie : très important pour les capteurs ──────────────────

    @Override
    protected void onResume() {
        super.onResume();
        // Les fragments gèrent leur propre register dans onResume
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Les fragments gèrent leur propre unregister dans onPause
        // → évite les fuites mémoire et économise la batterie
    }
}
