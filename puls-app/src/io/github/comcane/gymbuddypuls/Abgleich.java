package io.github.comcane.gymbuddypuls;

import android.app.job.JobInfo;
import android.app.job.JobParameters;
import android.app.job.JobScheduler;
import android.app.job.JobService;
import android.content.ComponentName;
import android.content.Context;
import android.content.SharedPreferences;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/** Schickt die Tageswerte etwa alle halbe Stunde an GymBuddy. Wann genau, entscheidet Android. */
public class Abgleich extends JobService {
    private static final int NR = 7;
    private static final ExecutorService ARBEIT = Executors.newSingleThreadExecutor();

    static boolean an(Context c) { return Puls.daten(c).getBoolean("samsung", false); }

    static void planen(Context c) {
        JobScheduler j = c.getSystemService(JobScheduler.class);
        if (!an(c)) { j.cancel(NR); return; }
        if (j.getPendingJob(NR) != null) return;
        j.schedule(new JobInfo.Builder(NR, new ComponentName(c, Abgleich.class)).setPeriodic(30 * 60_000L).setRequiredNetworkType(JobInfo.NETWORK_TYPE_ANY).setPersisted(true).build());
    }

    /** Liest und sendet im Hintergrund, danach läuft fertig, ebenfalls im Hintergrund. */
    static void jetzt(Context c, Runnable fertig) {
        Context a = c.getApplicationContext();
        ARBEIT.execute(() -> {
            try { senden(a); }
            finally { if (fertig != null) fertig.run(); }
        });
    }

    private static void senden(Context c) {
        SharedPreferences d = Puls.daten(c);
        String ziel = Puls.adresse(c), fehler;
        Quelle q = Quelle.finde(c);
        if (!an(c) || ziel == null || q == null) return;
        try {
            LocalDate heute = LocalDate.now();
            JSONObject tage = new JSONObject(), h = new JSONObject();
            for (int i = d.getLong("samsungzeit", 0) == 0 ? 29 : 2; i >= 0; i--) { // beim ersten Mal der letzte Monat, danach reichen drei Tage
                JSONObject w = q.tag(c, heute.minusDays(i));
                if (w.length() > 0) tage.put(heute.minusDays(i).toString(), w);
                h = w;
            }
            if (tage.length() == 0) fehler = "Samsung Health hat noch keine Werte geliefert.";
            else if (!Puls.schicken(ziel, new JSONObject().put("samsung", new JSONObject().put("tage", tage)).toString())) fehler = "Home Assistant war nicht erreichbar.";
            else {
                fehler = null;
                d.edit().putLong("samsungzeit", System.currentTimeMillis()).putString("samsungtext", kurz(h)).apply();
            }
        } catch (Exception | LinkageError e) {
            fehler = q.grund(e);
        }
        d.edit().putString("samsungfehler", fehler).apply();
    }

    private static String kurz(JSONObject w) {
        NumberFormat n = NumberFormat.getIntegerInstance(Locale.GERMANY);
        List<String> t = new ArrayList<>();
        if (w.has("aktivkalorien")) t.add(n.format(w.optDouble("aktivkalorien")) + " kcal aktiv");
        if (w.has("aktivzeit")) t.add(n.format(w.optDouble("aktivzeit")) + " min aktiv");
        if (w.has("schritte")) t.add(n.format(w.optDouble("schritte")) + " Schritte");
        return t.isEmpty() ? "Für heute noch keine Werte" : "Heute: " + String.join(", ", t);
    }

    @Override public boolean onStartJob(JobParameters p) {
        jetzt(this, () -> jobFinished(p, false));
        return true;
    }

    @Override public boolean onStopJob(JobParameters p) { return false; }
}
