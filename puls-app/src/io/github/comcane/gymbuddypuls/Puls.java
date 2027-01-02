package io.github.comcane.gymbuddypuls;

import android.Manifest;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ApplicationInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.UUID;

/** Gemeinsames: Einstellungen, Start und Stopp. */
final class Puls {
    static final String START = "io.github.comcane.gymbuddypuls.START", STOPP = "io.github.comcane.gymbuddypuls.STOPP";
    static final UUID DIENST = UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb");
    static final UUID MESSUNG = UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb");
    static final UUID MELDEN = UUID.fromString("00002902-0000-1000-8000-00805f9b34fb");

    private Puls() {}

    static SharedPreferences daten(Context c) {
        return c.getSharedPreferences("puls", Context.MODE_PRIVATE);
    }

    static String adresse(Context c) { return daten(c).getString("adresse", null); }
    static String band(Context c) { return daten(c).getString("band", null); }
    static String bandName(Context c) { return daten(c).getString("bandname", null); }

    /** Nur die Testfassung aus dem automatischen Bau ist debuggable. Sie darf ohne Band und ohne https laufen. */
    static boolean testfassung(Context c) { return (c.getApplicationInfo().flags & ApplicationInfo.FLAG_DEBUGGABLE) != 0; }
    static boolean testpuls(Context c) { return testfassung(c) && daten(c).getBoolean("test", false); }

    /** Nur Webhooks von Home Assistant, verschlüsselt. */
    static boolean gueltig(Context c, String adresse) {
        if (adresse == null) return false;
        Uri u = Uri.parse(adresse);
        boolean https = "https".equals(u.getScheme()) || testfassung(c) && "http".equals(u.getScheme());
        return https && u.getHost() != null && u.getUserInfo() == null && u.getPath() != null && u.getPath().startsWith("/api/webhook/") && u.getPath().length() > 14;
    }

    /** Sendet JSON an den Webhook, blockiert. */
    static boolean schicken(String ziel, String json) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(ziel).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setInstanceFollowRedirects(false);
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            try (OutputStream o = c.getOutputStream()) { o.write(json.getBytes("UTF-8")); }
            return c.getResponseCode() / 100 == 2;
        } catch (Exception e) {
            return false;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    static boolean darfBluetooth(Context c) {
        return c.checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) == PackageManager.PERMISSION_GRANTED
                && c.checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) == PackageManager.PERMISSION_GRANTED;
    }

    static boolean bereit(Context c) { return darfBluetooth(c) && band(c) != null && adresse(c) != null; }

    /** true, wenn die Messung läuft oder gestartet wurde. */
    static boolean start(Context c) {
        if (Dienst.laeuft) return true;
        if (!bereit(c)) return false;
        try {
            c.startForegroundService(new Intent(c, Dienst.class).setAction(START));
            return true;
        } catch (RuntimeException e) { // Android erlaubt den Start gerade nicht aus dem Hintergrund
            return false;
        }
    }

    static void stopp(Context c) {
        if (Dienst.laeuft) c.startService(new Intent(c, Dienst.class).setAction(STOPP));
    }

    static PendingIntent oeffnen(Context c) {
        return PendingIntent.getActivity(c, 1, new Intent(c, HauptSeite.class), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static PendingIntent link(Context c, String was) {
        return PendingIntent.getActivity(c, was.hashCode(), new Intent(c, Steuerung.class).setAction(Intent.ACTION_VIEW).setData(Uri.parse("gymbuddypuls://" + was)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
    }

    static NotificationManager melder(Context c) {
        NotificationManager m = c.getSystemService(NotificationManager.class);
        NotificationChannel k = new NotificationChannel("messung", "Laufende Messung", NotificationManager.IMPORTANCE_LOW);
        k.setShowBadge(false);
        m.createNotificationChannel(k);
        m.createNotificationChannel(new NotificationChannel("hinweis", "Start nicht möglich", NotificationManager.IMPORTANCE_HIGH));
        return m;
    }

    /** Wenn Home Assistant starten will, Android das aber gerade nicht zulässt. */
    static void hinweis(Context c) {
        boolean b = bereit(c);
        melder(c).notify(2, new Notification.Builder(c, "hinweis").setSmallIcon(R.drawable.herz).setAutoCancel(true)
                .setContentTitle(b ? "Pulsmessung starten?" : "GymBuddy Puls einrichten")
                .setContentText(b ? "Antippen startet die Messung." : "Es fehlt noch eine Angabe.")
                .setContentIntent(b ? link(c, "start") : oeffnen(c)).build());
    }
}
