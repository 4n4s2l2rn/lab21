package com.lab21.capteurs.sensors;

import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.lab21.capteurs.R;
import java.util.List;

/**
 * Partie 2 — Affichage des capteurs disponibles
 *
 * Liste tous les capteurs du device via sensorManager.getSensorList(TYPE_ALL)
 * et les affiche dans un RecyclerView avec : nom, type, fabricant, résolution, plage max.
 */
public class SensorListActivity extends AppCompatActivity {

    private SensorManager sensorManager;
    private RecyclerView recyclerView;
    private TextView tvCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_sensor_list);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(getString(R.string.sensor_list_title));
        }

        sensorManager = (SensorManager) getSystemService(SENSOR_SERVICE);
        recyclerView  = findViewById(R.id.rvSensors);
        tvCount       = findViewById(R.id.tvSensorCount);

        loadSensors();
    }

    private void loadSensors() {
        List<Sensor> sensors = sensorManager.getSensorList(Sensor.TYPE_ALL);
        tvCount.setText("Capteurs détectés : " + sensors.size());

        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(new SensorAdapter(sensors));
    }

    // ─── RecyclerView Adapter ─────────────────────────────────────────────

    static class SensorAdapter extends RecyclerView.Adapter<SensorAdapter.VH> {

        private final List<Sensor> sensors;

        SensorAdapter(List<Sensor> sensors) {
            this.sensors = sensors;
        }

        @NonNull
        @Override
        public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_sensor, parent, false);
            return new VH(v);
        }

        @Override
        public void onBindViewHolder(@NonNull VH holder, int position) {
            Sensor s = sensors.get(position);

            holder.tvName.setText(s.getName());
            holder.tvVendor.setText("Fabricant : " + s.getVendor());
            holder.tvType.setText("Type ID : " + s.getType());
            holder.tvResolution.setText(String.format("Résolution : %.6f", s.getResolution()));
            holder.tvMaxRange.setText(String.format("Plage max : %.2f", s.getMaximumRange()));
            holder.tvPower.setText(String.format("Consommation : %.2f mA", s.getPower()));

            // Badge virtuel vs matériel (API 24+)
            boolean isWakeUp = s.isWakeUpSensor();
            holder.tvBadge.setText(isWakeUp ? "WAKE-UP" : "NORMAL");
            holder.tvBadge.setBackgroundColor(
                isWakeUp
                    ? holder.itemView.getContext().getColor(R.color.badge_wakeup)
                    : holder.itemView.getContext().getColor(R.color.badge_normal)
            );
        }

        @Override
        public int getItemCount() { return sensors.size(); }

        static class VH extends RecyclerView.ViewHolder {
            TextView tvName, tvVendor, tvType, tvResolution, tvMaxRange, tvPower, tvBadge;
            VH(@NonNull View itemView) {
                super(itemView);
                tvName       = itemView.findViewById(R.id.tvSensorName);
                tvVendor     = itemView.findViewById(R.id.tvSensorVendor);
                tvType       = itemView.findViewById(R.id.tvSensorType);
                tvResolution = itemView.findViewById(R.id.tvSensorResolution);
                tvMaxRange   = itemView.findViewById(R.id.tvSensorMaxRange);
                tvPower      = itemView.findViewById(R.id.tvSensorPower);
                tvBadge      = itemView.findViewById(R.id.tvSensorBadge);
            }
        }
    }
}
