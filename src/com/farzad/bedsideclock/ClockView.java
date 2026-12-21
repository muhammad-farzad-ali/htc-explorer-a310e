package com.farzad.bedsideclock;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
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
    private final Calendar calendar = Calendar.getInstance();

    private String timeText = "";
    private String dateText = "";
    private boolean is24Hour;

    public ClockView(Context context, AttributeSet attrs) {
        super(context, attrs);
        timePaint.setColor(COLOR);
        timePaint.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        timePaint.setTextAlign(Paint.Align.CENTER);

        datePaint.setColor(COLOR);
        datePaint.setAlpha(190);
        datePaint.setTypeface(Typeface.SANS_SERIF);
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

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);

        // Largest time text that fits within 88% of the screen width.
        timePaint.setTextSize(100f);
        float measured = timePaint.measureText("00:00");
        float targetWidth = w * 0.88f;
        if (measured > 0) {
            timePaint.setTextSize(100f * targetWidth / measured);
        }
        datePaint.setTextSize(w * 0.062f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();

        Paint.FontMetrics tm = timePaint.getFontMetrics();
        float timeCenterY = h * 0.42f;
        float timeBaseline = timeCenterY - (tm.ascent + tm.descent) / 2f;
        canvas.drawText(timeText, w / 2f, timeBaseline, timePaint);

        Paint.FontMetrics dm = datePaint.getFontMetrics();
        float dateCenterY = timeBaseline + tm.descent + (h * 0.06f) - dm.ascent;
        canvas.drawText(dateText, w / 2f, dateCenterY, datePaint);
    }
}
