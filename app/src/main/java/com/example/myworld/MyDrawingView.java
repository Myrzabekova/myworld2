package com.example.myworld;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;
import android.view.ViewPropertyAnimator;

import java.util.Random;

/**
 * Упрощённый View - только планеты и звёзды
 * Простой и красивый космос!
 */
public class MyDrawingView extends View {

    private Paint paint;
    private Paint spacePaint;
    private int width, height;
    private Random random;

    // Звёзды
    private float[] starX = new float[80];
    private float[] starY = new float[80];
    private float[] starSize = new float[80];
    private float[] starAlpha = new float[80];
    private float[] starAlphaDelta = new float[80];

    // Анимация вращения планет
    private float earthRotation = 0;
    private float marsRotation = 0;
    private float saturnRotation = 0;
    private boolean animationEnabled = false;



    public MyDrawingView(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public MyDrawingView(Context context) {
        super(context);
    }

    private void init() {
        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        spacePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        random = new Random();
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        width = w;
        height = h;

        // Градиент космоса
        LinearGradient spaceGradient = new LinearGradient(
                0, 0, 0, height,
                new int[]{
                        Color.rgb(5, 5, 20),
                        Color.rgb(10, 5, 30),
                        Color.rgb(5, 10, 25),
                        Color.rgb(0, 0, 10)
                },
                new float[]{0f, 0.4f, 0.7f, 1f},
                Shader.TileMode.CLAMP
        );
        spacePaint.setShader(spaceGradient);

        // Инициализируем звёзды
        for (int i = 0; i < starX.length; i++) {
            starX[i] = random.nextFloat() * width;
            starY[i] = random.nextFloat() * height;
            starSize[i] = random.nextFloat() * 2.5f + 0.5f;
            starAlpha[i] = random.nextFloat() * 0.7f + 0.3f;
            starAlphaDelta[i] = random.nextFloat() * 0.015f - 0.0075f;
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (width == 0 || height == 0) return;

        // 1. Космос
        drawSpace(canvas);

        // 2. Звёзды
        drawStars(canvas);

        // 3. Планеты
        drawSaturn(canvas);
        drawEarth(canvas);
        drawMars(canvas);
        drawJupiter(canvas);

        // Анимация
        if (animationEnabled) {
            animate();
            invalidate();
        }
    }

    /**
     * 1. Космос с градиентом
     */
    private void drawSpace(Canvas canvas) {
        canvas.drawRect(0, 0, width, height, spacePaint);
    }

    /**
     * 2. Мерцающие звёзды
     */
    private void drawStars(Canvas canvas) {
        paint.setStyle(Paint.Style.FILL);

        for (int i = 0; i < starX.length; i++) {
            // Мерцание
            if (animationEnabled) {
                starAlpha[i] += starAlphaDelta[i];
                if (starAlpha[i] <= 0.3f || starAlpha[i] >= 1f) {
                    starAlphaDelta[i] = -starAlphaDelta[i];
                }
            }

            int alpha = (int)(starAlpha[i] * 255);
            paint.setColor(Color.argb(alpha, 255, 255, 255));
            canvas.drawCircle(starX[i], starY[i], starSize[i], paint);
        }
    }

    /**
     * 3. Планета Земля (синяя с зелёным)
     */
    private void drawEarth(Canvas canvas) {
        float earthX = width * 0.3f;
        float earthY = height * 0.5f;
        float earthRadius = width * 0.12f;

        canvas.save();
        canvas.rotate(earthRotation, earthX, earthY);

        // Градиент Земли
        RadialGradient earthGradient = new RadialGradient(
                earthX - earthRadius * 0.3f, earthY - earthRadius * 0.3f,
                earthRadius * 1.3f,
                new int[]{
                        Color.rgb(150, 200, 255),
                        Color.rgb(70, 130, 220),
                        Color.rgb(30, 80, 180)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        );

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(earthGradient);
        canvas.drawCircle(earthX, earthY, earthRadius, paint);
        paint.setShader(null);

        // Континенты (зелёные пятна)
        paint.setColor(Color.argb(120, 80, 160, 80));
        canvas.drawCircle(earthX - earthRadius * 0.3f, earthY - earthRadius * 0.2f, earthRadius * 0.3f, paint);
        canvas.drawOval(
                earthX, earthY,
                earthX + earthRadius * 0.6f, earthY + earthRadius * 0.5f,
                paint
        );

        canvas.restore();
    }

    /**
     * 4. Планета Марс (красная)
     */
    private void drawMars(Canvas canvas) {
        float marsX = width * 0.7f;
        float marsY = height * 0.35f;
        float marsRadius = width * 0.09f;

        canvas.save();
        canvas.rotate(marsRotation, marsX, marsY);

        // Градиент Марса
        RadialGradient marsGradient = new RadialGradient(
                marsX - marsRadius * 0.3f, marsY - marsRadius * 0.3f,
                marsRadius * 1.3f,
                new int[]{
                        Color.rgb(255, 180, 120),
                        Color.rgb(220, 100, 60),
                        Color.rgb(180, 60, 30)
                },
                new float[]{0f, 0.6f, 1f},
                Shader.TileMode.CLAMP
        );

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(marsGradient);
        canvas.drawCircle(marsX, marsY, marsRadius, paint);
        paint.setShader(null);

        // Кратеры
        paint.setColor(Color.argb(60, 100, 50, 30));
        canvas.drawCircle(marsX + marsRadius * 0.3f, marsY - marsRadius * 0.2f, marsRadius * 0.2f, paint);
        canvas.drawCircle(marsX - marsRadius * 0.3f, marsY + marsRadius * 0.3f, marsRadius * 0.25f, paint);

        canvas.restore();
    }

    /**
     * 5. Планета Сатурн (с кольцами)
     */
    private void drawSaturn(Canvas canvas) {
        float saturnX = width * 0.2f;
        float saturnY = height * 0.25f;
        float saturnRadius = width * 0.08f;

        canvas.save();
        canvas.rotate(saturnRotation * 0.5f, saturnX, saturnY);

        // Кольца (за планетой - нижняя часть)
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width * 0.015f);
        paint.setColor(Color.argb(100, 180, 160, 120));
        canvas.drawArc(
                saturnX - saturnRadius * 1.7f, saturnY - saturnRadius * 0.3f,
                saturnX + saturnRadius * 1.7f, saturnY + saturnRadius * 0.3f,
                0, 180, false, paint
        );

        // Сатурн
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(Color.rgb(230, 210, 150));
        canvas.drawCircle(saturnX, saturnY, saturnRadius, paint);

        // Полосы на планете
        paint.setColor(Color.argb(40, 180, 160, 100));
        canvas.drawOval(
                saturnX - saturnRadius, saturnY - saturnRadius * 0.5f,
                saturnX + saturnRadius, saturnY - saturnRadius * 0.1f,
                paint
        );

        // Кольца (перед планетой - верхняя часть)
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width * 0.015f);
        paint.setColor(Color.argb(150, 200, 180, 140));
        canvas.drawArc(
                saturnX - saturnRadius * 1.7f, saturnY - saturnRadius * 0.3f,
                saturnX + saturnRadius * 1.7f, saturnY + saturnRadius * 0.3f,
                180, 180, false, paint
        );

        canvas.restore();
    }

    /**
     * 6. Планета Юпитер (большая полосатая)
     */
    private void drawJupiter(Canvas canvas) {
        float jupiterX = width * 0.65f;
        float jupiterY = height * 0.7f;
        float jupiterRadius = width * 0.15f;

        // Градиент Юпитера
        RadialGradient jupiterGradient = new RadialGradient(
                jupiterX - jupiterRadius * 0.3f, jupiterY - jupiterRadius * 0.3f,
                jupiterRadius * 1.3f,
                new int[]{
                        Color.rgb(230, 200, 170),
                        Color.rgb(200, 160, 120),
                        Color.rgb(180, 140, 100)
                },
                new float[]{0f, 0.5f, 1f},
                Shader.TileMode.CLAMP
        );

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(jupiterGradient);
        canvas.drawCircle(jupiterX, jupiterY, jupiterRadius, paint);
        paint.setShader(null);

        // Полосы на Юпитере
        paint.setColor(Color.argb(60, 150, 100, 70));

        // Полоса 1
        canvas.drawOval(
                jupiterX - jupiterRadius, jupiterY - jupiterRadius * 0.6f,
                jupiterX + jupiterRadius, jupiterY - jupiterRadius * 0.3f,
                paint
        );

        // Полоса 2
        canvas.drawOval(
                jupiterX - jupiterRadius, jupiterY - jupiterRadius * 0.1f,
                jupiterX + jupiterRadius, jupiterY + jupiterRadius * 0.2f,
                paint
        );

        // Полоса 3
        canvas.drawOval(
                jupiterX - jupiterRadius, jupiterY + jupiterRadius * 0.3f,
                jupiterX + jupiterRadius, jupiterY + jupiterRadius * 0.6f,
                paint
        );

        // Большое красное пятно
        paint.setColor(Color.argb(80, 200, 80, 60));
        canvas.drawOval(
                jupiterX + jupiterRadius * 0.2f, jupiterY - jupiterRadius * 0.2f,
                jupiterX + jupiterRadius * 0.6f, jupiterY + jupiterRadius * 0.1f,
                paint
        );
    }

    /**
     * Анимация вращения планет
     *
     * @return
     */
    public ViewPropertyAnimator animate() {
        earthRotation += 0.3f;
        marsRotation += 0.25f;
        saturnRotation += 0.2f;

        if (earthRotation >= 360) earthRotation = 0;
        if (marsRotation >= 360) marsRotation = 0;
        if (saturnRotation >= 360) saturnRotation = 0;
        return null;
    }

    /**
     * Включить/выключить анимацию
     */
    public void toggleAnimation() {
        animationEnabled = !animationEnabled;
        if (animationEnabled) {
            invalidate();
        }
    }

    /**
     * Сброс анимации
     */
    public void resetAnimation() {
        earthRotation = 0;
        marsRotation = 0;
        saturnRotation = 0;
        invalidate();
    }
}