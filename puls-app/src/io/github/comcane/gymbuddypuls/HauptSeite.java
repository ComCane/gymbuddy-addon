package io.github.comcane.gymbuddypuls;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.StatusBarManager;
import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.bluetooth.le.BluetoothLeScanner;
import android.bluetooth.le.ScanCallback;
import android.bluetooth.le.ScanResult;
import android.bluetooth.le.ScanSettings;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.Icon;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.PowerManager;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.List;

@SuppressLint("MissingPermission")
public class HauptSeite extends Activity {
    private TextView puls, status, band, ziel;
    private Button los, wahl, kachel, akku;
    private View extra;
    private final Runnable neu = () -> runOnUiThread(this::malen);

    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout s = new LinearLayout(this);
        s.setOrientation(LinearLayout.VERTICAL);
        s.setPadding(dp(16), dp(16), dp(16), dp(24));
        s.addView(text("GymBuddy Puls", 26, R.color.text, true));

        puls = text("", 72, R.color.akzent, true);
        puls.setGravity(Gravity.CENTER);
        puls.setFontFeatureSettings("tnum");
        status = text("", 16, R.color.leise, false);
        status.setGravity(Gravity.CENTER);
        los = knopf("", true, v -> schalten());
        s.addView(karte(puls, status, los));

        band = text("", 16, R.color.leise, false);
        wahl = knopf("", false, v -> bandWaehlen());
        s.addView(karte(text("Band", 18, R.color.text, true), band, wahl));

        ziel = text("", 16, R.color.leise, false);
        s.addView(karte(text("Verbindung zu GymBuddy", 18, R.color.text, true), ziel));

        kachel = knopf("Kachel hinzufügen", false, v -> kachelHinzu());
        akku = knopf("Start aus dem Hintergrund erlauben", false, v -> akkuFrei());
        extra = karte(text("Schneller Start", 18, R.color.text, true), text("Die Kachel liegt in den Schnelleinstellungen. Ein Widget findest du in der Widget-Auswahl deines Startbildschirms.", 16, R.color.leise, false), kachel, akku);
        s.addView(extra);

        ScrollView r = new ScrollView(this);
        r.addView(s);
        setContentView(r);
        einrichten(getIntent());
    }

    @Override protected void onNewIntent(Intent i) { super.onNewIntent(i); setIntent(i); einrichten(i); }
    @Override protected void onStart() { super.onStart(); Dienst.hoerer.add(neu); malen(); }
    @Override protected void onStop() { Dienst.hoerer.remove(neu); super.onStop(); }

    private void malen() {
        puls.setText(Dienst.bpm > 0 ? "" + Dienst.bpm : "––");
        boolean b = Puls.bereit(this);
        status.setText(Dienst.laeuft ? Dienst.status : b ? "Messung ist aus" : "Noch nicht eingerichtet");
        los.setText(Dienst.laeuft ? "Messung stoppen" : "Messung starten");
        los.setEnabled(Dienst.laeuft || b);
        los.setAlpha(los.isEnabled() ? 1 : .45f);
        String n = Puls.bandName(this);
        boolean da = Puls.band(this) != null;
        band.setText(!da ? "Schalte „Herzfrequenz teilen“ ein und wähle dein Band hier aus. Es darf gerade mit keiner anderen Puls-App verbunden sein." : n != null ? n : "Band ohne Namen");
        wahl.setText(da ? "Anderes Band wählen" : "Band auswählen");
        String a = Puls.adresse(this);
        ziel.setText(a != null ? "Sendet an " + Uri.parse(a).getHost() : "Öffne in GymBuddy das Menü, dort „App und Home Assistant“ und „Puls aus einer Handy-App“. Tippe auf „Mit GymBuddy Puls verbinden“.");
        kachel.setVisibility(Build.VERSION.SDK_INT >= 33 && !Puls.daten(this).getBoolean("kachel", false) ? View.VISIBLE : View.GONE);
        akku.setVisibility(getSystemService(PowerManager.class).isIgnoringBatteryOptimizations(getPackageName()) ? View.GONE : View.VISIBLE);
    }

    private void schalten() {
        if (Dienst.laeuft) Puls.stopp(this);
        else if (!Puls.start(this)) Toast.makeText(this, "Android hat den Start nicht erlaubt. Versuch es noch einmal.", Toast.LENGTH_LONG).show();
    }

    /** Die Adresse kommt als Link aus GymBuddy. Gespeichert wird sie erst nach einer Rückfrage, denn auch fremde Seiten könnten so einen Link schicken. */
    private void einrichten(Intent i) {
        String a = i == null ? null : i.getStringExtra("adresse");
        if (a == null) return;
        i.removeExtra("adresse");
        if (!Puls.gueltig(this, a)) {
            new AlertDialog.Builder(this).setTitle("Adresse passt nicht").setMessage("Die Adresse muss mit https beginnen und zu Home Assistant gehören.").setPositiveButton("Okay", null).show();
            return;
        }
        new AlertDialog.Builder(this).setTitle("Puls an GymBuddy senden?").setMessage("Während einer Messung geht dein Puls an " + Uri.parse(a).getHost() + ". Bestätige nur, wenn das dein Home Assistant ist.")
                .setNegativeButton("Abbrechen", null).setPositiveButton("Verbinden", (d, w) -> {
                    Puls.daten(this).edit().putString("adresse", a).apply();
                    malen();
                    if (Puls.band(this) == null) bandWaehlen();
                }).show();
    }

    // ---------- Band auswählen ----------
    private void bandWaehlen() {
        if (Puls.darfBluetooth(this)) { suchen(); return; }
        requestPermissions(new String[]{Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT}, 1);
    }

    @Override public void onRequestPermissionsResult(int code, String[] p, int[] e) {
        super.onRequestPermissionsResult(code, p, e);
        if (code != 1) return;
        if (Puls.darfBluetooth(this)) suchen();
        else new AlertDialog.Builder(this).setTitle("Bluetooth fehlt").setMessage("Ohne „Geräte in der Nähe“ findet die App dein Band nicht.").setNegativeButton("Abbrechen", null)
                .setPositiveButton("Einstellungen", (d, w) -> startActivity(new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:" + getPackageName())))).show();
    }

    private void suchen() {
        BluetoothManager m = getSystemService(BluetoothManager.class);
        BluetoothAdapter a = m == null ? null : m.getAdapter();
        BluetoothLeScanner sc = a == null || !a.isEnabled() ? null : a.getBluetoothLeScanner();
        if (sc == null) { Toast.makeText(this, "Schalte zuerst Bluetooth ein.", Toast.LENGTH_LONG).show(); return; }
        Puls.stopp(this);
        List<String> adr = new ArrayList<>(), namen = new ArrayList<>();
        ArrayAdapter<String> liste = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, namen);
        ScanCallback fund = new ScanCallback() {
            @Override public void onScanResult(int typ, ScanResult r) {
                String n = Dienst.name(r), x = r.getDevice().getAddress();
                int i = adr.indexOf(x);
                if (i < 0) { adr.add(x); namen.add(n != null ? n : "Band ohne Namen"); }
                else if (n != null) namen.set(i, n);
                liste.notifyDataSetChanged();
            }
        };
        AlertDialog d = new AlertDialog.Builder(this).setTitle("Suche nach Bändern …").setAdapter(liste, (q, i) -> {
            String n = namen.get(i);
            Puls.daten(this).edit().putString("band", adr.get(i)).putString("bandname", n.equals("Band ohne Namen") ? null : n).putBoolean("test", false).apply();
            malen();
            meldungErlauben();
        }).setNegativeButton("Abbrechen", null).create();
        d.setOnDismissListener(q -> { try { sc.stopScan(fund); } catch (RuntimeException e) { /* Bluetooth ging aus */ } });
        d.show();
        sc.startScan(Dienst.filter(), new ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), fund);
        puls.postDelayed(() -> { if (d.isShowing() && adr.isEmpty()) d.setTitle("Noch nichts gefunden. Ist „Herzfrequenz teilen“ an?"); }, 12_000);
    }

    /** Wird genau einmal gefragt. Die Messung läuft auch ohne Benachrichtigung. */
    private void meldungErlauben() {
        if (Build.VERSION.SDK_INT < 33 || Puls.daten(this).getBoolean("gefragt", false) || checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) return;
        Puls.daten(this).edit().putBoolean("gefragt", true).apply();
        requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 2);
    }

    private void kachelHinzu() {
        if (Build.VERSION.SDK_INT < 33) return;
        getSystemService(StatusBarManager.class).requestAddTileService(new ComponentName(this, Kachel.class), getString(R.string.kachel), Icon.createWithResource(this, R.drawable.herz), getMainExecutor(), e -> {
            if (e == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ADDED || e == StatusBarManager.TILE_ADD_REQUEST_RESULT_TILE_ALREADY_ADDED) {
                Puls.daten(this).edit().putBoolean("kachel", true).apply();
                malen();
            }
        });
    }

    @SuppressLint("BatteryLife")
    private void akkuFrei() {
        try { startActivity(new Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, Uri.parse("package:" + getPackageName()))); }
        catch (ActivityNotFoundException e) { startActivity(new Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS)); }
    }

    // ---------- Bausteine ----------
    private int dp(float x) { return Math.round(x * getResources().getDisplayMetrics().density); }

    private TextView text(String t, int sp, int farbe, boolean fett) {
        TextView v = new TextView(this);
        v.setText(t);
        v.setTextSize(sp);
        v.setTextColor(getColor(farbe));
        if (fett) v.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        v.setPadding(0, 0, 0, dp(4));
        return v;
    }

    private GradientDrawable flaeche(int farbe, int rund) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(getColor(farbe));
        g.setCornerRadius(dp(rund));
        return g;
    }

    private View karte(View... inhalt) {
        LinearLayout k = new LinearLayout(this);
        k.setOrientation(LinearLayout.VERTICAL);
        k.setPadding(dp(16), dp(16), dp(16), dp(16));
        k.setBackground(flaeche(R.color.karte, 18));
        for (View v : inhalt) k.addView(v);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(12);
        k.setLayoutParams(p);
        return k;
    }

    private Button knopf(String t, boolean haupt, View.OnClickListener f) {
        Button b = new Button(this, null, 0, android.R.style.Widget_DeviceDefault_Button_Borderless);
        b.setText(t);
        b.setAllCaps(false);
        b.setTextSize(17);
        b.setTypeface(Typeface.create("sans-serif-medium", Typeface.BOLD));
        b.setTextColor(getColor(haupt ? R.color.aufakzent : R.color.text));
        b.setBackground(flaeche(haupt ? R.color.akzent : R.color.knopf, 14));
        b.setMinHeight(dp(52));
        b.setPadding(dp(16), dp(10), dp(16), dp(10));
        b.setOnClickListener(f);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.topMargin = dp(10);
        b.setLayoutParams(p);
        return b;
    }
}
