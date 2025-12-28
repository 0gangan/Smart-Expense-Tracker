package com.example.smart_expense_tracker.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

public class CategoryPieChartView extends View {

    private Paint piePaint;
    private Paint centerPaint;
    private RectF pieRect;

    private int[] colors = {
            0xFFFF6B6B,
            0xFF4ECDC4,
            0xFF45B7D1,
            0xFF96CEB4
    };

    private float[] percentages = {0.45f, 0.30f, 0.15f, 0.10f};

    private float startAngle = -90;
    private int strokeWidth = 30;

    public CategoryPieChartView(Context context) {
        super(context);
        init();
    }

    public CategoryPieChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public CategoryPieChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        piePaint = new Paint();
        piePaint.setAntiAlias(true);
        piePaint.setStyle(Paint.Style.STROKE);
        piePaint.setStrokeWidth(strokeWidth);

        centerPaint = new Paint();
        centerPaint.setAntiAlias(true);
        centerPaint.setColor(0xFFFFFFFF);

        pieRect = new RectF();
    }

    public void setPercentages(float[] newPercentages) {
        if (newPercentages.length == 4) {
            percentages = newPercentages;
        }
        invalidate();
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int size = Math.min(MeasureSpec.getSize(widthMeasureSpec), MeasureSpec.getSize(heightMeasureSpec));
        setMeasuredDimension(size, size);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        float padding = strokeWidth / 2 + 10;
        pieRect.set(padding, padding, w - padding, h - padding);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float centerX = getWidth() / 2;
        float centerY = getHeight() / 2;
        float radius = (Math.min(getWidth(), getHeight()) - strokeWidth - 20) / 2;

        pieRect.set(
                centerX - radius,
                centerY - radius,
                centerX + radius,
                centerY + radius
        );

        float sweepAngle;
        for (int i = 0; i < percentages.length; i++) {
            sweepAngle = percentages[i] * 360;
            piePaint.setColor(colors[i]);
            canvas.drawArc(pieRect, startAngle, sweepAngle, false, piePaint);
            startAngle += sweepAngle;
        }

        float centerRadius = radius - strokeWidth / 2 - 2;
        canvas.drawCircle(centerX, centerY, centerRadius, centerPaint);
    }
}
