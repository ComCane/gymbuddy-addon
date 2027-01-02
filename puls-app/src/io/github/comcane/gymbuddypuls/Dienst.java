package io.github.comcane.gymbuddypuls;

import android.annotation.SuppressLint;
import android.app.Notification;
import android.app.PendingIntent;
import android.app.Service;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothDevice;
import android.bluetooth.BluetoothGatt;
import android.bluetooth.BluetoothGattCallback;
import android.bluetooth.BluetoothGattCharacteristic;
import android.bluetooth.BluetoothGattDescriptor;
import android.bluetooth.BluetoothGattService;
import android.bluetooth.BluetoothManager;
import android.bluetooth.BluetoothProfile;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanFilter;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.Intent;
import android.content.pm.ServiceInfo;
import android.graphics.drawable.Icon;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.ParcelUuid;
import android.os.PowerManager;
import android.os.SystemClock;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;
import java.util.concurrent.CopyOnWriteArraySet;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Sucht das Band, liest den Puls und schickt ihn alle fünf Sekunden an Home Assistant. Läuft nur während der Messung. */
@SuppressLint("MissingPermission")
public class Dienst extends Service {
    static volatile boolean laeuft;
    static volatile int bpm;
    static volatile String status = "";
    static final CopyOnWriteArraySet<Runnable> hoerer = new CopyOnWriteArraySet<>();

    private static final long TAKT = 5000, OHNE_PULS = 15 * 60_000, HOECHSTENS = 4 * 3600_000L;
    private final Handler h = new Handler(Looper.getMainLooper());
    private final ExecutorService netz = Executors.newSingleThreadExecutor();
    private volatile boolean sendet, netzfehler;
    private BluetoothGatt gatt;
    private BluetoothLeScanner scanner;
    private PowerManager.WakeLock wach;
    private long beginn, letzterPuls, gesendet, gezeigt;
    private int versuche;

    @Override public IBinder onBind(Intent i) { return null; }

    @Override public int onStartCommand(Intent i, int flags, int id) {
        if (i != null && Puls.STOPP.equals(i.getAction())) {
            beenden();
            return START_NOT_STICKY;
        }
        if (laeuft) return START_STICKY;
        // Startet Android den Dienst nach einem Abbruch neu, läuft die Messung weiter, aber nicht länger als vier Stunden ab Beginn
        long jetzt = System.currentTimeMillis(), alt = Puls.daten(this).getLong("beginn", 0);
        boolean neustart = i == null;
        try {
            startForeground(1, meldung(), ServiceInfo.FOREGROUND_SERVICE_TYPE_CONNECTED_DEVICE);
        } catch (RuntimeException e) {
            stopSelf();
            return START_NOT_STICKY;
        }
        if (!Puls.bereit(this) || neustart && jetzt - alt > HOECHSTENS) {
            beenden();
            return START_NOT_STICKY;
        }
        laeuft = true;
        beginn = SystemClock.elapsedRealtime() - (neustart ? Math.max(0, jetzt - alt) : 0);
        if (!neustart) Puls.daten(this).edit().putLong("beginn", jetzt).apply();
        letzterPuls = SystemClock.elapsedRealtime();
        versuche = 0;
        wach = getSystemService(PowerManager.class).newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "gymbuddypuls:messung");
        wach.acquire(HOECHSTENS);
        h.post(pruefen);
        suchen();
        return START_STICKY;
    }

    private final Runnable pruefen = new Runnable() {
        @Override public void run() {
            long t = SystemClock.elapsedRealtime();
            if (t - beginn > HOECHSTENS || t - letzterPuls > OHNE_PULS) {
                beenden();
                return;
            }
            if (bpm > 0 && t - letzterPuls > 15_000) {
                bpm = 0;
                zeigen(status);
            }
            h.postDelayed(this, 10_000);
        }
    };

    // ---------- Band ----------
    private void suchen() {
        if (!laeuft) return;
        h.removeCallbacks(sucheAus);
        if (Puls.testpuls(this)) {
            zeigen("Testband verbunden");
            h.post(test);
            return;
        }
        BluetoothManager m = getSystemService(BluetoothManager.class);
        BluetoothAdapter a = m == null ? null : m.getAdapter();
        if (a == null || !a.isEnabled() || a.getBluetoothLeScanner() == null) {
            zeigen("Bluetooth ist aus");
            h.postDelayed(this::suchen, 5000);
            return;
        }
        zeigen(versuche > 1 ? "Band nicht gefunden, suche weiter" : "Suche das Band");
        scanner = a.getBluetoothLeScanner();
        try {
            scanner.startScan(filter(), new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), fund);
        } catch (RuntimeException e) {
            scanner = null;
        }
        h.postDelayed(sucheAus, 20_000);
    }

    static List<ScanFilter> filter() {
        return List.of(new ScanFilter.Builder().setServiceUuid(new ParcelUuid(Puls.DIENST)).build());
    }

    private final Runnable sucheAus = () -> {
        sucheStopp();
        versuche++;
        h.postDelayed(this::suchen, versuche < 10 ? 8000 : 30_000);
    };

    private void sucheStopp() {
        h.removeCallbacks(sucheAus);
        if (scanner != null) try { scanner.stopScan(fund); } catch (RuntimeException e) { /* Bluetooth ging aus */ }
        scanner = null;
    }

    private final ScanCallback fund = new ScanCallback() {
        @Override public void onScanResult(int typ, ScanResult r) {
            h.post(() -> {
                if (!laeuft || scanner == null) return;
                BluetoothDevice d = r.getDevice();
                String name = name(r), soll = Puls.bandName(Dienst.this);
                // Manche Bänder wechseln ihre Adresse, dann zählt der Name
                if (!d.getAddress().equals(Puls.band(Dienst.this)) && (name == null || !name.equals(soll))) return;
                sucheStopp();
                verbinden(d);
            });
        }
    };

    static String name(ScanResult r) {
        String n = r.getScanRecord() == null ? null : r.getScanRecord().getDeviceName();
        try { return n != null ? n : r.getDevice().getName(); } catch (RuntimeException e) { return null; }
    }

    private void verbinden(BluetoothDevice d) {
        zeigen("Verbinde mit dem Band");
        gatt = d.connectGatt(this, false, band, BluetoothDevice.TRANSPORT_LE);
        h.postDelayed(zuLang, 25_000);
    }

    private final Runnable zuLang = () -> getrennt(gatt);

    private void getrennt(BluetoothGatt g) {
        if (g == null || g != gatt) return;
        h.removeCallbacks(zuLang);
        trennen();
        if (!laeuft) return;
        bpm = 0;
        versuche++;
        zeigen("Verbindung zum Band verloren");
        h.postDelayed(this::suchen, 3000);
    }

    private void trennen() {
        BluetoothGatt g = gatt;
        gatt = null;
        if (g != null) try { g.disconnect(); g.close(); } catch (RuntimeException e) { /* schon getrennt */ }
    }

    private final BluetoothGattCallback band = new BluetoothGattCallback() {
        @Override public void onConnectionStateChange(BluetoothGatt g, int s, int neu) {
            h.post(() -> {
                if (g != gatt) return;
                if (neu == BluetoothProfile.STATE_CONNECTED && s == BluetoothGatt.GATT_SUCCESS) { if (!g.discoverServices()) getrennt(g); }
                else if (neu == BluetoothProfile.STATE_DISCONNECTED || s != BluetoothGatt.GATT_SUCCESS) getrennt(g);
            });
        }

        @SuppressWarnings("deprecation")
        @Override public void onServicesDiscovered(BluetoothGatt g, int s) {
            h.post(() -> {
                if (g != gatt) return;
                BluetoothGattService d = g.getService(Puls.DIENST);
                BluetoothGattCharacteristic c = d == null ? null : d.getCharacteristic(Puls.MESSUNG);
                BluetoothGattDescriptor e = c == null ? null : c.getDescriptor(Puls.MELDEN);
                if (e == null || !g.setCharacteristicNotification(c, true)) { getrennt(g); return; }
                e.setValue(BluetoothGattDescriptor.ENABLE_NOTIFICATION_VALUE);
                if (!g.writeDescriptor(e)) getrennt(g);
            });
        }

        @Override public void onDescriptorWrite(BluetoothGatt g, BluetoothGattDescriptor d, int s) {
            h.post(() -> {
                if (g != gatt) return;
                if (s != BluetoothGatt.GATT_SUCCESS) { getrennt(g); return; }
                h.removeCallbacks(zuLang);
                versuche = 0;
                zeigen("Verbunden, warte auf Puls");
            });
        }

        @SuppressWarnings("deprecation")
        @Override public void onCharacteristicChanged(BluetoothGatt g, BluetoothGattCharacteristic c) {
            byte[] w = c.getValue();
            int p = lesen(w);
            h.post(() -> { if (g == gatt) neuerPuls(p); });
        }
    };

    /** Heart Rate Measurement: Bit 0 der Flags sagt, ob der Wert ein oder zwei Bytes hat. */
    static int lesen(byte[] w) {
        if (w == null || w.length < 2) return 0;
        if ((w[0] & 1) == 0) return w[1] & 255;
        return w.length < 3 ? 0 : (w[1] & 255) | (w[2] & 255) << 8;
    }

    private final Runnable test = new Runnable() {
        @Override public void run() {
            if (!laeuft) return;
            neuerPuls(lesen(new byte[]{0, (byte) (110 + (SystemClock.elapsedRealtime() / 1000) % 20)}));
            h.postDelayed(this, 1000);
        }
    };

    // ---------- Senden ----------
    private void neuerPuls(int p) {
        if (!laeuft || p < 25 || p > 250) return;
        long t = SystemClock.elapsedRealtime();
        letzterPuls = t;
        bpm = p;
        if (t - gesendet >= TAKT - 300 && !sendet) {
            gesendet = t;
            sendet = true;
            String ziel = Puls.adresse(this);
            netz.execute(() -> {
                netzfehler = !schicken(ziel, p);
                sendet = false;
            });
        }
        String s = netzfehler ? "Kein Kontakt zu Home Assistant" : "Messung läuft";
        if (t - gezeigt >= TAKT || !s.equals(status)) zeigen(s);
        else for (Runnable r : hoerer) r.run();
    }

    private static boolean schicken(String ziel, int p) {
        HttpURLConnection c = null;
        try {
            c = (HttpURLConnection) new URL(ziel).openConnection();
            c.setConnectTimeout(8000);
            c.setReadTimeout(8000);
            c.setInstanceFollowRedirects(false);
            c.setRequestMethod("POST");
            c.setRequestProperty("Content-Type", "application/json");
            c.setDoOutput(true);
            try (OutputStream o = c.getOutputStream()) { o.write(("{\"bpm\":" + p + "}").getBytes("UTF-8")); }
            return c.getResponseCode() / 100 == 2;
        } catch (Exception e) {
            return false;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    // ---------- Anzeige ----------
    private void zeigen(String s) {
        status = s;
        gezeigt = SystemClock.elapsedRealtime();
        if (laeuft) Puls.melder(this).notify(1, meldung());
        rundruf();
    }

    private void rundruf() {
        for (Runnable r : hoerer) r.run();
        Widget.zeichnen(this);
        Kachel.auffrischen(this);
    }

    private Notification meldung() {
        PendingIntent stopp = PendingIntent.getService(this, 3, new Intent(this, Dienst.class).setAction(Puls.STOPP), PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        Puls.melder(this);
        return new Notification.Builder(this, "messung").setSmallIcon(R.drawable.herz).setOngoing(true).setOnlyAlertOnce(true).setShowWhen(false)
                .setCategory(Notification.CATEGORY_WORKOUT).setForegroundServiceBehavior(Notification.FOREGROUND_SERVICE_IMMEDIATE)
                .setContentTitle(bpm > 0 ? "Puls " + bpm : "Pulsmessung").setContentText(status.isEmpty() ? "Startet" : status)
                .setContentIntent(Puls.oeffnen(this))
                .addAction(new Notification.Action.Builder(Icon.createWithResource(this, R.drawable.herz), "Stopp", stopp).build()).build();
    }

    private void beenden() {
        laeuft = false;
        stopForeground(STOP_FOREGROUND_REMOVE);
        stopSelf();
    }

    @Override public void onDestroy() {
        laeuft = false;
        bpm = 0;
        status = "";
        sucheStopp();
        h.removeCallbacksAndMessages(null);
        trennen();
        netz.shutdown();
        if (wach != null && wach.isHeld()) wach.release();
        rundruf();
        super.onDestroy();
    }
}
