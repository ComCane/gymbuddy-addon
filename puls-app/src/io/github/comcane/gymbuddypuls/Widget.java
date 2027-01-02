package io.github.comcane.gymbuddypuls;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.widget.RemoteViews;

/** Ein Feld auf dem Startbildschirm: zeigt den Puls, Antippen startet und stoppt. */
public class Widget extends AppWidgetProvider {
    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { zeichnen(c); }

    static void zeichnen(Context c) {
        AppWidgetManager m = AppWidgetManager.getInstance(c);
        ComponentName n = new ComponentName(c, Widget.class);
        if (m == null || m.getAppWidgetIds(n).length == 0) return;
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.w_puls, !Dienst.laeuft ? "Start" : Dienst.bpm > 0 ? "" + Dienst.bpm : "––");
        v.setTextViewText(R.id.w_text, Dienst.laeuft ? "Stopp" : "Puls");
        v.setOnClickPendingIntent(android.R.id.background, Puls.link(c, "umschalten"));
        m.updateAppWidget(n, v);
    }
}
