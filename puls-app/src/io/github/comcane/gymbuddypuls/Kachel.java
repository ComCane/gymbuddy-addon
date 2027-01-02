package io.github.comcane.gymbuddypuls;

import android.app.PendingIntent;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

public class Kachel extends TileService {
    private static String zuletzt = "";

    /** Nur bei echten Änderungen, sonst baut Android die Kachel alle fünf Sekunden neu auf. */
    static void auffrischen(Context c) {
        String s = Dienst.laeuft + "";
        if (s.equals(zuletzt)) return;
        zuletzt = s;
        try { requestListeningState(c, new ComponentName(c, Kachel.class)); } catch (RuntimeException e) { /* keine Kachel angelegt */ }
    }

    private final Runnable malen = this::malen;

    private void malen() {
        Tile t = getQsTile();
        if (t == null) return;
        t.setState(Dienst.laeuft ? Tile.STATE_ACTIVE : Tile.STATE_INACTIVE);
        t.setSubtitle(!Dienst.laeuft ? "Aus" : Dienst.bpm > 0 ? Dienst.bpm + " bpm" : "An");
        t.updateTile();
    }

    @Override public void onStartListening() { Dienst.hoerer.add(malen); malen(); }
    @Override public void onStopListening() { Dienst.hoerer.remove(malen); }

    @SuppressWarnings("deprecation")
    @Override public void onClick() {
        if (Dienst.laeuft) { Puls.stopp(this); return; }
        if (Puls.start(this)) return;
        Intent i = new Intent(this, HauptSeite.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= 34) startActivityAndCollapse(PendingIntent.getActivity(this, 4, i, PendingIntent.FLAG_IMMUTABLE));
        else startActivityAndCollapse(i);
    }
}
