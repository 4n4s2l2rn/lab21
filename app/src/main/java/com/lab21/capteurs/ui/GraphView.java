package com.lab21.capteurs.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

/**
 * Partie 3 — Graphe temps réel des mesures capteur
 *
 * Vue personnalisée qui trace une courbe animée des dernières N valeurs
 * reçues d'un capteur. Utilise un buffer circulaire pour les performances.
 *
 * Usage XML :
 *   <com.lab21.capteurs.ui.GraphView
 *       android:layout_width="match_parent"
 *       android:layout_height="150dp"/>
 *
 * Usage Java :
 *   graphView.setColor(Color.CYAN);
 *   graphView.setLabel("Accél. X (m/s²)");
 *   graphView.addValue(event.values[0]);
 */
public class GraphView extends View {

    // ─── Buffer circulaire ────────────────────────────────────────────────
    private static final int BUFFER_SIZE = 200;
    private final float[] buffer = new float[BUFFER_SIZE];
    private int head = 0;      // prochain indice d'écriture
    private int count = 0;     // nombre de valeurs valides
    private float minVal = Float.MAX_VALUE;
    private float maxVal = Float.MIN_VALUE;

    // ─── Outils de dessin ─────────────────────────────────────────────────
    private final Paint paintLine   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintFill   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintAxis   = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintLabel  = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path  path        = new Path();
    private final Path  fillPath    = new Path();

    private String label = "";

    // ─── Constructeurs ────────────────────────────────────────────────────

    public GraphView(Context context) {
        super(context);
        init();
    }

    public GraphView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Couleur par défaut : vert vif
        setColor(Color.parseColor("#00E676"));

        paintAxis.setColor(Color.parseColor("#444444"));
        paintAxis.setStrokeWidth(1f);
        paintAxis.setStyle(Paint.Style.STROKE);

        paintLabel.setColor(Color.WHITE);
        paintLabel.setTextSize(28f);
    }

    // ─── API publique ─────────────────────────────────────────────────────

    /** Définit la couleur de la courbe (ex: Color.CYAN) */
    public void setColor(int color) {
        paintLine.setColor(color);
        paintLine.setStrokeWidth(3f);
        paintLine.setStyle(Paint.Style.STROKE);

        // Remplissage semi-transparent
        int alpha = Color.alpha(color);
        paintFill.setColor(Color.argb(50,
            Color.red(color), Color.green(color), Color.blue(color)));
        paintFill.setStyle(Paint.Style.FILL);
    }

    /** Libellé affiché en haut à gauche */
    public void setLabel(String label) {
        this.label = label;
    }

    /** Ajoute une nouvelle valeur et déclenche un redessin */
    public void addValue(float value) {
        buffer[head] = value;
        head = (head + 1) % BUFFER_SIZE;
        if (count < BUFFER_SIZE) count++;

        // Mise à jour des extrema (fenêtre glissante)
        minVal = Float.MAX_VALUE;
        maxVal = -Float.MAX_VALUE;
        for (int i = 0; i < count; i++) {
            int idx = (head - count + i + BUFFER_SIZE) % BUFFER_SIZE;
            if (buffer[idx] < minVal) minVal = buffer[idx];
            if (buffer[idx] > maxVal) maxVal = buffer[idx];
        }

        // Éviter division par zéro
        if (Math.abs(maxVal - minVal) < 0.001f) {
            minVal -= 1f;
            maxVal += 1f;
        }

        // Invalider = demander un redessin sur le thread UI
        postInvalidate();
    }

    /** Remet le graphe à zéro */
    public void reset() {
        count = 0;
        head = 0;
        invalidate();
    }

    // ─── Dessin ───────────────────────────────────────────────────────────

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        float padH = 20f;   // padding horizontal
        float padV = 30f;   // padding vertical

        // Fond légèrement coloré
        canvas.drawColor(Color.parseColor("#1A1A2E"));

        // Axe zéro
        float zeroY = valueToY(0f, h, padV);
        canvas.drawLine(padH, zeroY, w - padH, zeroY, paintAxis);

        // Label
        if (!label.isEmpty()) {
            canvas.drawText(label, padH + 4, padV + 20, paintLabel);
        }

        // Min/Max texte
        paintLabel.setTextSize(22f);
        canvas.drawText(String.format("%.2f", maxVal), 4, padV + 4, paintLabel);
        canvas.drawText(String.format("%.2f", minVal), 4, h - padV, paintLabel);
        paintLabel.setTextSize(28f);

        if (count < 2) return;

        // Construire le chemin de la courbe
        path.reset();
        fillPath.reset();

        float stepX = (w - 2 * padH) / (float)(count - 1);
        boolean first = true;

        for (int i = 0; i < count; i++) {
            int idx = (head - count + i + BUFFER_SIZE) % BUFFER_SIZE;
            float x = padH + i * stepX;
            float y = valueToY(buffer[idx], h, padV);

            if (first) {
                path.moveTo(x, y);
                fillPath.moveTo(x, h - padV);  // bas du graphe
                fillPath.lineTo(x, y);
                first = false;
            } else {
                path.lineTo(x, y);
                fillPath.lineTo(x, y);
            }
        }

        // Fermer le remplissage
        fillPath.lineTo(padH + (count - 1) * stepX, h - padV);
        fillPath.close();

        canvas.drawPath(fillPath, paintFill);
        canvas.drawPath(path, paintLine);
    }

    /** Convertit une valeur en coordonnée Y dans le canvas */
    private float valueToY(float value, int h, float padV) {
        float normalized = (value - minVal) / (maxVal - minVal);
        return h - padV - normalized * (h - 2 * padV);
    }
}
