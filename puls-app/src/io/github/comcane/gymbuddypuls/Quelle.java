package io.github.comcane.gymbuddypuls;

import android.app.Activity;
import android.content.Context;
import java.time.LocalDate;
import java.util.function.Consumer;
import org.json.JSONException;
import org.json.JSONObject;

/** Woher die Tageswerte kommen. Der Teil für Samsung Health steckt in der Klasse Samsung (Ordner samsung) und fehlt im öffentlichen Bau, weil das SDK von Samsung nicht weitergegeben werden darf. */
abstract class Quelle {
    /** Fragt nach dem Lesezugriff. Beide Rückrufe kommen auf dem Hauptthread. */
    abstract void erlauben(Activity a, Consumer<Boolean> fertig, Consumer<Throwable> fehler);

    /** Werte eines Tages, blockiert. */
    abstract JSONObject tag(Context c, LocalDate tag) throws Exception;

    /** Verständlicher Grund für einen Fehler. */
    abstract String grund(Throwable t);

    /** true, wenn Samsung Health selbst eine Lösung anzeigt, zum Beispiel ein Update. */
    boolean loesen(Activity a, Throwable t) { return false; }

    static Quelle finde(Context c) {
        if (Puls.testfassung(c) && Puls.daten(c).getBoolean("stest", false)) return new Probe();
        try { return (Quelle) Class.forName("io.github.comcane.gymbuddypuls.Samsung").getDeclaredConstructor().newInstance(); }
        catch (ReflectiveOperationException | LinkageError e) { return null; }
    }

    /** Feste Werte für die Prüfung im Emulator. */
    private static final class Probe extends Quelle {
        @Override void erlauben(Activity a, Consumer<Boolean> fertig, Consumer<Throwable> fehler) { fertig.accept(true); }
        @Override JSONObject tag(Context c, LocalDate tag) throws JSONException { return new JSONObject().put("aktivkalorien", 412.5).put("aktivzeit", 43).put("schritte", 7918); }
        @Override String grund(Throwable t) { return String.valueOf(t); }
    }
}
