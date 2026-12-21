package com.farzad.bedsideclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Starts the clock automatically after a reboot. */
public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context context, Intent intent) {
        Intent clock = new Intent(context, ClockActivity.class);
        clock.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(clock);
    }
}
