package com.example.smart_expense_tracker.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;

public class DailyExpenseBarChartView extends View {

    private Paint barPaint;
    private Paint textPaint;
    private List<Float> expenseData;
    private List<String> dayLabels;
    private float maxExpense;
    private int barColor = 0xFF2196F3;
    private int textColor = 0xFF666666;

    private int barWidth = 20;
    private int barSpacing = 15;
    private int bottomPadding = 30;
    private int topPadding = 10;

    public DailyExpenseBarChartView(Context context) {
        super(context);
        init();
    }

    public DailyExpenseBarChartView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public DailyExpenseBarChartView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        barPaint = new Paint();
        barPaint.setColor(barColor);
        barPaint.setAntiAlias(true);

        textPaint = new Paint();
        textPaint.setColor(textColor);
        textPaint.setTextSize(24);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setAntiAlias(true);

        expenseData = new ArrayList<>();
        dayLabels = new ArrayList<>();
        generateSampleData();
    }

    public void setData(List<Float> expenses) {
        expenseData.clear();
        expenseData.addAll(expenses);

        dayLabels.clear();
        for (int i = 0; i < expenses.size(); i++) {
            dayLabels.add(String.valueOf(i + 1));
        }

        maxExpense = 0;
        for (Float expense : expenses) {
            if (expense > maxExpense) {
                maxExpense = expense;
            }
        }
        if (maxExpense == 0) {
            maxExpense = 100;
        }

        invalidate();
    }

    private void generateSampleData() {
        expenseData.clear();
        dayLabels.clear();

        for (int i = 1; i <= 31; i++) {
            expenseData.add((float) (Math.random() * 50 + 5));
            dayLabels.add(String.valueOf(i));
        }

        maxExpense = 55;
    }

    @Override
    protected void onMeasure(int widthMeasureSpec, int heightMeasureSpec) {
        int desiredHeight = 150;
        int heightMode = MeasureSpec.getMode(heightMeasureSpec);
        int heightSize = MeasureSpec.getSize(heightMeasureSpec);

        int height;
        if (heightMode == MeasureSpec.EXACTLY) {
            height = heightSize;
        } else if (heightMode == MeasureSpec.AT_MOST) {
            height = Math.min(desiredHeight, heightSize);
        } else {
            height = desiredHeight;
        }

        setMeasuredDimension(MeasureSpec.getSize(widthMeasureSpec), height);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        if (expenseData.isEmpty()) {
            return;
        }

        int chartHeight = getHeight() - bottomPadding - topPadding;
        float startX = 30;
        float totalWidth = getWidth() - startX - 30;
        float availableWidth = totalWidth;
        float actualBarSpacing = Math.min(barSpacing, availableWidth / expenseData.size() - barWidth);
        float totalBarWidth = expenseData.size() * barWidth;
        float totalSpacing = availableWidth - totalBarWidth;
        actualBarSpacing = totalSpacing / (expenseData.size() - 1);

        if (actualBarSpacing < 5) {
            actualBarSpacing = 5;
        }

        for (int i = 0; i < expenseData.size(); i++) {
            float expense = expenseData.get(i);
            float barHeight = (expense / maxExpense) * chartHeight;

            float barX = startX + i * (barWidth + actualBarSpacing);
            float barY = getHeight() - bottomPadding - barHeight;

            RectF barRect = new RectF(barX, barY, barX + barWidth, getHeight() - bottomPadding);
            canvas.drawRoundRect(barRect, 4, 4, barPaint);

            if (i < dayLabels.size()) {
                String label = dayLabels.get(i);
                if (i % 5 == 0 || i == expenseData.size() - 1) {
                    textPaint.setTextSize(20);
                    canvas.drawText(label, barX + barWidth / 2, getHeight() - 8, textPaint);
                }
            }
        }
    }
}
