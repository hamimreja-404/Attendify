package com.example.myapplication;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.OvershootInterpolator;

public class FaceBoxOverlay extends View {

    private Paint boxPaint, textPaint, tickPaint;
    private RectF currentRect = null; 
    private String faceName = null;
    private boolean showTick = false;
    private float tickScale = 0f; 

    public FaceBoxOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        // Green Box Paint
        boxPaint = new Paint();
        boxPaint.setColor(Color.parseColor("#00C853")); 
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(8f);
        boxPaint.setStrokeCap(Paint.Cap.ROUND);
        boxPaint.setAntiAlias(true);

        // Name Text Paint
        textPaint = new Paint();
        textPaint.setColor(Color.WHITE);
        textPaint.setTextSize(50f);
        textPaint.setFakeBoldText(true);
        textPaint.setShadowLayer(4f, 0, 0, Color.BLACK);

        // Big Green Tick Paint
        tickPaint = new Paint();
        tickPaint.setColor(Color.parseColor("#00C853"));
        tickPaint.setStyle(Paint.Style.STROKE);
        tickPaint.setStrokeWidth(16f);
        tickPaint.setStrokeCap(Paint.Cap.ROUND);
        tickPaint.setAntiAlias(true);
    }

    // Called from Activity to update face position
    public void setFace(RectF rect, String name) {
        this.faceName = name;
        this.currentRect = rect; 
        invalidate(); // Redraw view
    }

    // Trigger the success animation
    public void showSuccessTick() {
        showTick = true;
        ValueAnimator animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setInterpolator(new OvershootInterpolator());
        animator.setDuration(400);
        animator.addUpdateListener(anim -> {
            tickScale = (float) anim.getAnimatedValue();
            invalidate();
        });
        animator.start();
        
        // Hide after 1.5 seconds
        postDelayed(() -> {
            showTick = false;
            faceName = null; 
            currentRect = null;
            invalidate();
        }, 1500);
    }
    
    // Reset the view (clear boxes)
    public void reset() {
        targetRect = null;
        currentRect = null;
        faceName = null;
        showTick = false;
        invalidate();
    }
    
    // Dummy variable for reset
    private RectF targetRect;

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (showTick) {
            float cx = getWidth() / 2f;
            float cy = getHeight() / 2f;
            float size = 120f * tickScale;
            
            Path tickPath = new Path();
            tickPath.moveTo(cx - size, cy);
            tickPath.lineTo(cx - size/3, cy + size * 0.8f);
            tickPath.lineTo(cx + size, cy - size * 0.8f);
            canvas.drawPath(tickPath, tickPaint);
            
            if (faceName != null) {
                float textWidth = textPaint.measureText(faceName);
                canvas.drawText(faceName, cx - textWidth / 2, cy + size + 100, textPaint);
            }
            return; 
        }

        if (currentRect != null) {
            canvas.drawRoundRect(currentRect, 30f, 30f, boxPaint);
            if (faceName != null) {
                canvas.drawText(faceName, currentRect.left, currentRect.top - 20, textPaint);
            }
        }
    }
}