package com.farzad.bedsideclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/**
 * Fullscreen clock face: huge HH:MM, date underneath.
 * Follows the system 12/24-hour preference.
 */
public class ClockView extends View {
    private static final int COLOR = 0xFFFF6A00;

    private final Paint timePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint datePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Rect timeBounds = new Rect();
    private final Rect dateBounds = new Rect();
    private final Calendar calendar = Calendar.getInstance();

    private String timeText = "";
    private String dateText = "";
    private boolean is24Hour;
    private int rotationSteps;

    public ClockView(Context context, AttributeSet attrs) {
        super(context, attrs);
        timePaint.setColor(COLOR);
        timePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        timePaint.setTextAlign(Paint.Align.CENTER);

        datePaint.setColor(COLOR);
        datePaint.setAlpha(190);
        datePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        datePaint.setTextAlign(Paint.Align.CENTER);

        is24Hour = android.text.format.DateFormat.is24HourFormat(context);
        setBackgroundColor(0xFF000000);
        updateTime();
    }

    /** Re-reads the clock and invalidates the view. */
    public void updateTime() {
        calendar.setTimeInMillis(System.currentTimeMillis());
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        if (!is24Hour) {
            hour = hour % 12;
            if (hour == 0) hour = 12;
        }
        int minute = calendar.get(Calendar.MINUTE);
        timeText = String.format(Locale.US, "%02d:%02d", hour, minute);

        Date now = new Date(calendar.getTimeInMillis());
        dateText = new SimpleDateFormat("EEE, d MMM", Locale.getDefault()).format(now);
        invalidate();
    }

    /** Rotates the clock face in 90-degree steps (0..3) clockwise. */
    public void setRotationSteps(int steps) {
        rotationSteps = ((steps % 4) + 4) % 4;
        invalidate();
    }

    private void updateTextSizes(int logicalWidth) {
        // Largest time text that fits within 88% of the logical width.
        timePaint.setTextSize(100f);
        float measured = timePaint.measureText("00:00");
        float targetWidth = logicalWidth * 0.88f;
        if (measured > 0) {
            timePaint.setTextSize(100f * targetWidth / measured);
        }
        datePaint.setTextSize(logicalWidth * 0.075f);
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        boolean swap = (rotationSteps % 2) == 1;
        updateTextSizes(swap ? h : w);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();

        boolean swap = (rotationSteps % 2) == 1;
        int lw = swap ? h : w;
        int lh = swap ? w : h;
        updateTextSizes(lw);

        canvas.save();
        switch (rotationSteps) {
            case 1:
                canvas.translate(w, 0);
                canvas.rotate(90);
                break;
            case 2:
                canvas.translate(w, h);
                canvas.rotate(180);
                break;
            case 3:
                canvas.translate(0, h);
                canvas.rotate(270);
                break;
            default:
                break;
        }

        // Center the time+date in the upper area, leaving the bottom strip
        // free for the tap-to-show controls on any aspect ratio/density.
        timePaint.getTextBounds(timeText, 0, timeText.length(), timeBounds);
        datePaint.getTextBounds(dateText, 0, dateText.length(), dateBounds);
        float timeHeight = timeBounds.height();
        float dateHeight = dateBounds.height();
        float gap = lh * 0.045f;
        float groupHeight = timeHeight + gap + dateHeight;
        float usableHeight = lh * 0.83f;
        float top = Math.max(0f, (usableHeight - groupHeight) / 2f);

        float timeBaseline = top + timeHeight / 2f
                - (timeBounds.top + timeBounds.bottom) / 2f;
        canvas.drawText(timeText, lw / 2f, timeBaseline, timePaint);

        float dateBaseline = top + timeHeight + gap + dateHeight / 2f
                - (dateBounds.top + dateBounds.bottom) / 2f;
        canvas.drawText(dateText, lw / 2f, dateBaseline, datePaint);

        canvas.restore();
    }
}
