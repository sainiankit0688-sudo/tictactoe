package com.example.tictactoe;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class ConfettiView extends View {

    private static final int PARTICLE_COUNT = 120;
    private static final long ANIMATION_DURATION = 3500;

    private final List<Particle> particles = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private ValueAnimator animator;
    private final Random random = new Random();

    private final int[] COLORS = {
            Color.parseColor("#FF6B6B"),
            Color.parseColor("#4ECDC4"),
            Color.parseColor("#FFE66D"),
            Color.parseColor("#A29BFE"),
            Color.parseColor("#FD79A8"),
            Color.parseColor("#55EFC4"),
            Color.parseColor("#FDCB6E"),
            Color.parseColor("#74B9FF")
    };

    public ConfettiView(Context context) {
        super(context);
    }

    public ConfettiView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public ConfettiView(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    private static class Particle {
        float x, y;
        float vx, vy;       // velocity
        float rotation;
        float rotationSpeed;
        float size;
        int color;
        int shape;          // 0 = rect, 1 = circle, 2 = triangle
        float alpha;
        float initialY;
    }

    public void startConfetti() {
        setVisibility(VISIBLE);
        particles.clear();

        int w = getWidth();
        int h = getHeight();
        if (w == 0) w = 1080;
        if (h == 0) h = 1920;

        for (int i = 0; i < PARTICLE_COUNT; i++) {
            Particle p = new Particle();
            p.x = random.nextFloat() * w;
            p.initialY = -random.nextFloat() * h * 0.5f;  // start above screen
            p.y = p.initialY;
            p.vx = (random.nextFloat() - 0.5f) * 6f;
            p.vy = random.nextFloat() * 8f + 4f;
            p.rotation = random.nextFloat() * 360f;
            p.rotationSpeed = (random.nextFloat() - 0.5f) * 12f;
            p.size = random.nextFloat() * 16f + 8f;
            p.color = COLORS[random.nextInt(COLORS.length)];
            p.shape = random.nextInt(3);
            p.alpha = 1f;
            particles.add(p);
        }

        if (animator != null) animator.cancel();

        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(ANIMATION_DURATION);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            float progress = (float) animation.getAnimatedValue();
            int screenH = getHeight() == 0 ? 1920 : getHeight();

            for (Particle p : particles) {
                p.y += p.vy;
                p.x += p.vx;
                p.rotation += p.rotationSpeed;
                // fade out in last 30% of animation
                if (progress > 0.7f) {
                    p.alpha = 1f - ((progress - 0.7f) / 0.3f);
                }
            }
            invalidate();

            if (progress >= 1f) {
                stopConfetti();
            }
        });
        animator.start();
    }

    public void stopConfetti() {
        if (animator != null) animator.cancel();
        particles.clear();
        setVisibility(GONE);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        for (Particle p : particles) {
            paint.setColor(p.color);
            paint.setAlpha((int) (p.alpha * 255));

            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rotation);

            switch (p.shape) {
                case 0: // rectangle
                    canvas.drawRect(-p.size / 2, -p.size / 4, p.size / 2, p.size / 4, paint);
                    break;
                case 1: // circle
                    canvas.drawCircle(0, 0, p.size / 2, paint);
                    break;
                case 2: // square
                    canvas.drawRect(-p.size / 2, -p.size / 2, p.size / 2, p.size / 2, paint);
                    break;
            }
            canvas.restore();
        }
    }
}
