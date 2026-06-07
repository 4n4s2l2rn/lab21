package com.lab21.capteurs.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.DecelerateInterpolator;

/**
 * Partie 7 — Vue boussole personnalisée
 *
 * Dessine une boussole analogique avec :
 *  - Cadran avec graduations tous les 10°
 *  - Rose des vents (N, NE, E, SE, S, SW, W, NW)
 *  - Aiguille rouge/blanche animée
 *  - Degrés affichés au centre
 */
public class CompassView extends View {

    // ─── Outils de dessin ─────────────────────────────────────────────────
    private final Paint paintBg        = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintRim       = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintNeedle    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintNeedleSth = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintText      = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintTick      = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paintCenter    = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path  needlePath     = new Path();

    // ─── État ─────────────────────────────────────────────────────────────
    private float targetAzimuth  = 0f;
    private float currentAzimuth = 0f;
    private String directionLabel = "N";
    private ValueAnimator animator;

    // ─── Constructeurs ────────────────────────────────────────────────────

    public CompassView(Context context) {
        super(context); init();
    }
    public CompassView(Context context, AttributeSet attrs) {
        super(context, attrs); init();
    }

    private void init() {
        paintBg.setColor(Color.parseColor("#1A1A2E"));
        paintBg.setStyle(Paint.Style.FILL);

        paintRim.setColor(Color.parseColor("#E8C97B"));
        paintRim.setStyle(Paint.Style.STROKE);
        paintRim.setStrokeWidth(6f);

        paintNeedle.setColor(Color.parseColor("#FF3D3D"));
        paintNeedle.setStyle(Paint.Style.FILL);

        paintNeedleSth.setColor(Color.WHITE);
        paintNeedleSth.setStyle(Paint.Style.FILL);

        paintText.setColor(Color.WHITE);
        paintText.setTextAlign(Paint.Align.CENTER);

        paintTick.setColor(Color.parseColor("#888888"));
        paintTick.setStrokeWidth(2f);
        paintTick.setStyle(Paint.Style.STROKE);

        paintCenter.setColor(Color.parseColor("#E8C97B"));
        paintCenter.setStyle(Paint.Style.FILL);
    }

    // ─── API publique ─────────────────────────────────────────────────────

    /**
     * Met à jour la direction de la boussole avec une animation fluide.
     * @param azimuthDegrees angle en degrés [0, 360[
     * @param direction      label cardinal ("N", "NE", etc.)
     */
    public void setAzimuth(float azimuthDegrees, String direction) {
        this.directionLabel = direction;

        // Gérer la transition circulaire 359° → 1° sans rotation de 358°
        float delta = azimuthDegrees - targetAzimuth;
        if (delta > 180f)  delta -= 360f;
        if (delta < -180f) delta += 360f;
        targetAzimuth = currentAzimuth + delta;

        if (animator != null) animator.cancel();

        animator = ValueAnimator.ofFloat(currentAzimuth, targetAzimuth);
        animator.setDuration(300);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> {
            currentAzimuth = (float) a.getAnimatedValue();
            invalidate();
        });
        animator.start();
    }

    // ─── Dessin ───────────────────────────────────────────────────────────

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        float cx = w / 2f;
        float cy = h / 2f;
        float radius = Math.min(cx, cy) * 0.9f;

        // Fond circulaire
        canvas.drawCircle(cx, cy, radius, paintBg);
        canvas.drawCircle(cx, cy, radius, paintRim);

        // Graduations
        drawTicks(canvas, cx, cy, radius);

        // Étiquettes cardinales
        drawCardinalLabels(canvas, cx, cy, radius);

        // Aiguille (rotate autour du centre)
        canvas.save();
        canvas.rotate(-currentAzimuth, cx, cy);
        drawNeedle(canvas, cx, cy, radius);
        canvas.restore();

        // Point central
        canvas.drawCircle(cx, cy, 12f, paintCenter);

        // Degrés + direction au centre
        paintText.setTextSize(radius * 0.12f);
        paintText.setColor(Color.parseColor("#E8C97B"));
        canvas.drawText(directionLabel, cx, cy - radius * 0.25f, paintText);

        paintText.setTextSize(radius * 0.09f);
        paintText.setColor(Color.WHITE);
        canvas.drawText(String.format("%.1f°", (currentAzimuth % 360 + 360) % 360),
            cx, cy + radius * 0.35f, paintText);
    }

    private void drawTicks(Canvas canvas, float cx, float cy, float r) {
        for (int angle = 0; angle < 360; angle += 10) {
            float rad = (float) Math.toRadians(angle);
            boolean isMajor = angle % 30 == 0;
            float tickLen = isMajor ? r * 0.12f : r * 0.06f;
            paintTick.setStrokeWidth(isMajor ? 3f : 1.5f);
            paintTick.setColor(isMajor
                ? Color.parseColor("#CCCCCC") : Color.parseColor("#555555"));

            float x1 = cx + (float) Math.sin(rad) * (r - tickLen);
            float y1 = cy - (float) Math.cos(rad) * (r - tickLen);
            float x2 = cx + (float) Math.sin(rad) * r;
            float y2 = cy - (float) Math.cos(rad) * r;
            canvas.drawLine(x1, y1, x2, y2, paintTick);
        }
    }

    private void drawCardinalLabels(Canvas canvas, float cx, float cy, float r) {
        String[] labels = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};
        int[] angles    = {  0,   45,  90,  135, 180,  225, 270,  315};
        float labelR = r * 0.75f;

        for (int i = 0; i < labels.length; i++) {
            float rad = (float) Math.toRadians(angles[i]);
            float x = cx + (float) Math.sin(rad) * labelR;
            float y = cy - (float) Math.cos(rad) * labelR;

            paintText.setTextSize(r * (labels[i].length() == 1 ? 0.13f : 0.09f));
            paintText.setColor(labels[i].equals("N")
                ? Color.parseColor("#FF3D3D") : Color.WHITE);
            // Ajustement vertical
            canvas.drawText(labels[i], x, y + paintText.getTextSize() / 3, paintText);
        }
    }

    private void drawNeedle(Canvas canvas, float cx, float cy, float r) {
        float needleW = r * 0.06f;
        float tipN = cy - r * 0.55f;   // pointe Nord (rouge)
        float tipS = cy + r * 0.4f;    // pointe Sud (blanc)

        // Moitié Nord (rouge)
        needlePath.reset();
        needlePath.moveTo(cx, tipN);
        needlePath.lineTo(cx - needleW, cy);
        needlePath.lineTo(cx + needleW, cy);
        needlePath.close();
        canvas.drawPath(needlePath, paintNeedle);

        // Moitié Sud (blanche)
        needlePath.reset();
        needlePath.moveTo(cx, tipS);
        needlePath.lineTo(cx - needleW, cy);
        needlePath.lineTo(cx + needleW, cy);
        needlePath.close();
        canvas.drawPath(needlePath, paintNeedleSth);
    }
}
