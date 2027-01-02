package io.github.comcane.gymbuddypuls;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

/** Start und Stopp durch Home Assistant oder eine Automations-App. */
public class Empfaenger extends BroadcastReceiver {
    @Override public void onReceive(Context c, Intent i) {
        if (Puls.STOPP.equals(i.getAction())) Puls.stopp(c);
        else if (Puls.START.equals(i.getAction()) && !Puls.start(c)) Puls.hinweis(c);
    }
}
