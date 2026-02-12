package com.example.myapplication;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

public class EnrollmentOverlay extends View {

    private Paint eraserPaint, darkOverlayPaint, ringPaint, guidePaint;
    private RectF ovalRect = new RectF();
    private int totalSteps = 5;
    private int currentStep = 0;
    private boolean faceDetected = false;

    public EnrollmentOverlay(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null); // Required for the cutout effect
        init();
    }

    private void init() {
        // 1. Paint to darken the screen
        darkOverlayPaint = new Paint();
        darkOverlayPaint.setColor(Color.parseColor("#99000000")); // 60% Black

        // 2. Paint to "erase" the oval hole
        eraserPaint = new Paint();
        eraserPaint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.CLEAR));
        eraserPaint.setAntiAlias(true);

        // 3. Paint for the Progress Ring
        ringPaint = new Paint();
        ringPaint.setStyle(Paint.Style.STROKE);
        ringPaint.setStrokeWidth(12f);
        ringPaint.setStrokeCap(Paint.Cap.ROUND);
        ringPaint.setAntiAlias(true);

        // 4. Paint for the Guide (Red/Green outline)
        guidePaint = new Paint();
        guidePaint.setStyle(Paint.Style.STROKE);
        guidePaint.setStrokeWidth(4f);
        guidePaint.setAntiAlias(true);
    }

    public void setProgress(int step, int maxSteps) {
        this.currentStep = step;
        this.totalSteps = maxSteps;
        invalidate();
    }

    public void setFaceDetected(boolean detected) {
        this.faceDetected = detected;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();
        
        // Define the Oval Size (centered)
        float ovalW = width * 0.7f;
        float ovalH = height * 0.5f;
        float left = (width - ovalW) / 2;
        float top = (height - ovalH) / 2;
        ovalRect.set(left, top, left + ovalW, top + ovalH);

        // 1. Draw Dark Overlay
        canvas.drawRect(0, 0, width, height, darkOverlayPaint);

        // 2. Erase the Oval Hole
        canvas.drawOval(ovalRect, eraserPaint);

        // 3. Draw the Status Ring (Red = No Face, Green = Face)
        if (faceDetected) {
            guidePaint.setColor(Color.GREEN);
            ringPaint.setColor(Color.GREEN);
        } else {
            guidePaint.setColor(Color.RED);
            ringPaint.setColor(Color.RED);
        }
        
        // Thin guide line always visible
        canvas.drawOval(ovalRect, guidePaint);

        // 4. Draw Progress Arcs (The "Filling" effect)
        // We draw arcs based on how many photos we've taken
        if (currentStep > 0) {
            float sweepAngle = 360f * ((float) currentStep / totalSteps);
            // Draw arc starting from top (-90 degrees)
            canvas.drawArc(ovalRect, -90, sweepAngle, false, ringPaint);
        }
    }
}