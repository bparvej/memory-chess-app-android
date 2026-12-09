package com.bparvej.memorychess.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bparvej.memorychess.model.PegColor;

public class SplashBoardView extends View {

    private Paint boardPaint;
    private Paint rimPaint;
    private Paint holePaint;
    private Paint pegWoodPaint;
    private Paint centerCupPaint;
    private Paint centerCupRimPaint;
    private Paint centerSlotPaint;

    private float centerX;
    private float centerY;
    private float boardRadius;
    private float pegRadius;
    private float centerCupRadius;

    private float rotationAngle = 0f;
    private float colorPhase = 0f;
    private ValueAnimator rotationAnimator;
    private ValueAnimator colorPhaseAnimator;

    // 24 pegs total: 16 outer, 8 inner
    private static final int OUTER_PEG_COUNT = 16;
    private static final int INNER_PEG_COUNT = 8;
    private final PegColor[] pegColors = new PegColor[OUTER_PEG_COUNT + INNER_PEG_COUNT];

    public SplashBoardView(Context context) {
        super(context);
        init();
    }

    public SplashBoardView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public SplashBoardView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        boardPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        rimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        rimPaint.setStyle(Paint.Style.STROKE);
        rimPaint.setColor(Color.parseColor("#2C1810"));

        holePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        holePaint.setColor(Color.parseColor("#26140B"));

        pegWoodPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        centerCupPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerCupPaint.setColor(Color.parseColor("#3E2723"));

        centerCupRimPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerCupRimPaint.setStyle(Paint.Style.STROKE);
        centerCupRimPaint.setColor(Color.parseColor("#D7CCC8"));
        centerCupRimPaint.setStrokeWidth(4f);

        centerSlotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        centerSlotPaint.setColor(Color.WHITE);

        // Assign colors evenly across 24 pegs
        PegColor[] allColors = PegColor.values();
        for (int i = 0; i < pegColors.length; i++) {
            pegColors[i] = allColors[i % allColors.length];
        }

        setupAnimations();
    }

    private void setupAnimations() {
        // Continuous smooth rotation
        rotationAnimator = ValueAnimator.ofFloat(0f, 360f);
        rotationAnimator.setDuration(16000);
        rotationAnimator.setInterpolator(new LinearInterpolator());
        rotationAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rotationAnimator.addUpdateListener(animation -> {
            rotationAngle = (float) animation.getAnimatedValue();
            invalidate();
        });

        // Color wave phase shift
        colorPhaseAnimator = ValueAnimator.ofFloat(0f, (float) (Math.PI * 2));
        colorPhaseAnimator.setDuration(6000);
        colorPhaseAnimator.setInterpolator(new LinearInterpolator());
        colorPhaseAnimator.setRepeatCount(ValueAnimator.INFINITE);
        colorPhaseAnimator.addUpdateListener(animation -> colorPhase = (float) animation.getAnimatedValue());
    }

    public void startAnimation() {
        if (rotationAnimator != null && !rotationAnimator.isRunning()) {
            rotationAnimator.start();
        }
        if (colorPhaseAnimator != null && !colorPhaseAnimator.isRunning()) {
            colorPhaseAnimator.start();
        }
    }

    public void stopAnimation() {
        if (rotationAnimator != null) {
            rotationAnimator.cancel();
        }
        if (colorPhaseAnimator != null) {
            colorPhaseAnimator.cancel();
        }
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startAnimation();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        stopAnimation();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Math.min(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec));
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        centerX = w / 2.0f;
        centerY = h / 2.0f;
        boardRadius = (Math.min(w, h) / 2.0f) * 0.92f;
        pegRadius = boardRadius * 0.082f;
        centerCupRadius = boardRadius * 0.22f;

        RadialGradient woodGradient = new RadialGradient(
                centerX, centerY, boardRadius,
                new int[]{Color.parseColor("#7A594E"), Color.parseColor("#4E342E"), Color.parseColor("#2D1D19")},
                new float[]{0.0f, 0.70f, 1.0f},
                Shader.TileMode.CLAMP
        );
        boardPaint.setShader(woodGradient);
        rimPaint.setStrokeWidth(boardRadius * 0.06f);

        LinearGradient pegGradient = new LinearGradient(
                0, 0, pegRadius * 2, pegRadius * 2,
                Color.parseColor("#D7CCC8"), Color.parseColor("#8D6E63"),
                Shader.TileMode.CLAMP
        );
        pegWoodPaint.setShader(pegGradient);
    }

    @Override
    protected void onDraw(@NonNull Canvas canvas) {
        super.onDraw(canvas);

        if (boardRadius <= 0) return;

        canvas.save();
        canvas.rotate(rotationAngle, centerX, centerY);

        // Draw Outer Board
        canvas.drawCircle(centerX, centerY, boardRadius, boardPaint);
        canvas.drawCircle(centerX, centerY, boardRadius - (rimPaint.getStrokeWidth() / 2), rimPaint);

        // Draw Rings
        Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setColor(Color.parseColor("#3B2621"));
        ringPaint.setStrokeWidth(3f);
        canvas.drawCircle(centerX, centerY, boardRadius * 0.72f, ringPaint);
        canvas.drawCircle(centerX, centerY, boardRadius * 0.42f, ringPaint);

        // Draw Center Cup Slot
        drawCenterCup(canvas);

        // Draw Peg Sockets & Animating Pegs
        drawPegs(canvas);

        canvas.restore();
    }

    private void drawCenterCup(Canvas canvas) {
        // Outer Center Cup Rim
        canvas.drawCircle(centerX, centerY, centerCupRadius, centerCupPaint);
        canvas.drawCircle(centerX, centerY, centerCupRadius, centerCupRimPaint);

        // Center White Oval Slot (matching screenshot)
        float slotWidth = centerCupRadius * 0.95f;
        float slotHeight = centerCupRadius * 0.52f;
        RectF slotRect = new RectF(
                centerX - slotWidth / 2f,
                centerY - slotHeight / 2f,
                centerX + slotWidth / 2f,
                centerY + slotHeight / 2f
        );
        canvas.drawRoundRect(slotRect, slotHeight / 2f, slotHeight / 2f, centerSlotPaint);

        // Inner dark pill hole inside white center slot
        Paint innerPillPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPillPaint.setColor(Color.parseColor("#4A4A4A"));
        float pillW = slotWidth * 0.55f;
        float pillH = slotHeight * 0.42f;
        RectF pillRect = new RectF(
                centerX - pillW / 2f,
                centerY - pillH / 2f,
                centerX + pillW / 2f,
                centerY + pillH / 2f
        );
        canvas.drawRoundRect(pillRect, pillH / 2f, pillH / 2f, innerPillPaint);
    }

    private void drawPegs(Canvas canvas) {
        float outerRadius = boardRadius * 0.72f;
        float innerRadius = boardRadius * 0.42f;

        int pegIndex = 0;

        // Outer Ring - 16 pegs
        for (int i = 0; i < OUTER_PEG_COUNT; i++) {
            double angleRad = Math.toRadians((360.0 / OUTER_PEG_COUNT) * i);
            float px = (float) (centerX + outerRadius * Math.cos(angleRad));
            float py = (float) (centerY + outerRadius * Math.sin(angleRad));
            drawSinglePeg(canvas, px, py, pegIndex++);
        }

        // Inner Ring - 8 pegs
        for (int i = 0; i < INNER_PEG_COUNT; i++) {
            double angleRad = Math.toRadians((360.0 / INNER_PEG_COUNT) * i + 11.25);
            float px = (float) (centerX + innerRadius * Math.cos(angleRad));
            float py = (float) (centerY + innerRadius * Math.sin(angleRad));
            drawSinglePeg(canvas, px, py, pegIndex++);
        }
    }

    private void drawSinglePeg(Canvas canvas, float x, float y, int index) {
        // Draw Socket Hole
        canvas.drawCircle(x, y, pegRadius * 1.1f, holePaint);

        // Determine color animation state based on wave function
        // 2 to 4 pegs pop up with vibrant colors, others stay wooden socket/peg
        double wave = Math.sin(colorPhase + (index * 0.5));
        boolean isColorRevealed = wave > 0.45;

        if (isColorRevealed) {
            PegColor color = pegColors[index % pegColors.length];
            Paint colorPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            colorPaint.setColor(color.getColorInt());

            float revealScale = (float) Math.min(1.0, (wave - 0.45) * 2.0 + 0.5);
            float currentPegRadius = pegRadius * revealScale;

            canvas.drawCircle(x, y, currentPegRadius, colorPaint);

            // Subtle highlight rim
            Paint highlight = new Paint(Paint.ANTI_ALIAS_FLAG);
            highlight.setStyle(Paint.Style.STROKE);
            highlight.setColor(Color.argb(120, 255, 255, 255));
            highlight.setStrokeWidth(3f);
            canvas.drawCircle(x, y, currentPegRadius, highlight);
        } else {
            // Neutral Wooden Peg top
            canvas.drawCircle(x, y, pegRadius * 0.88f, pegWoodPaint);

            Paint pegRim = new Paint(Paint.ANTI_ALIAS_FLAG);
            pegRim.setStyle(Paint.Style.STROKE);
            pegRim.setColor(Color.parseColor("#4E342E"));
            pegRim.setStrokeWidth(2f);
            canvas.drawCircle(x, y, pegRadius * 0.88f, pegRim);
        }
    }
}
