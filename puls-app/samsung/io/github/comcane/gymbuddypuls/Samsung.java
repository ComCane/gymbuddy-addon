package io.github.comcane.gymbuddypuls;

import android.app.Activity;
import android.content.Context;
import android.os.Looper;
import com.samsung.android.sdk.health.data.HealthDataService;
import com.samsung.android.sdk.health.data.HealthDataStore;
import com.samsung.android.sdk.health.data.data.AggregateOperation;
import com.samsung.android.sdk.health.data.data.AggregatedData;
import com.samsung.android.sdk.health.data.error.HealthDataException;
import com.samsung.android.sdk.health.data.error.ResolvablePlatformException;
import com.samsung.android.sdk.health.data.permission.AccessType;
import com.samsung.android.sdk.health.data.permission.Permission;
import com.samsung.android.sdk.health.data.request.AggregateRequest;
import com.samsung.android.sdk.health.data.request.DataType;
import com.samsung.android.sdk.health.data.request.DataTypes;
import com.samsung.android.sdk.health.data.request.LocalTimeFilter;
import java.time.Duration;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import org.json.JSONObject;

/** Liest Tageswerte aus Samsung Health. Wird nur mit dem Samsung Health Data SDK gebaut, siehe LIES.md. */
public final class Samsung extends Quelle {
    private final Permission aktiv = Permission.of(DataTypes.ACTIVITY_SUMMARY, AccessType.READ), schritte = Permission.of(DataTypes.STEPS, AccessType.READ);

    private Set<Permission> rechte() {
        Set<Permission> s = new HashSet<>();
        s.add(aktiv);
        s.add(schritte);
        return s;
    }

    @Override void erlauben(Activity a, Consumer<Boolean> fertig, Consumer<Throwable> fehler) {
        try {
            HealthDataStore h = HealthDataService.getStore(a);
            h.getGrantedPermissionsAsync(rechte()).setCallback(Looper.getMainLooper(), da -> {
                if (da.containsAll(rechte())) { fertig.accept(true); return; }
                try { h.requestPermissionsAsync(rechte(), a).setCallback(Looper.getMainLooper(), neu -> fertig.accept(!neu.isEmpty()), fehler); }
                catch (RuntimeException e) { fehler.accept(e); }
            }, fehler);
        } catch (RuntimeException e) { fehler.accept(e); }
    }

    @Override JSONObject tag(Context c, LocalDate tag) throws Exception {
        HealthDataStore h = HealthDataService.getStore(c);
        Set<Permission> da = h.getGrantedPermissionsAsync(rechte()).get(20, TimeUnit.SECONDS);
        if (da.isEmpty()) throw new HealthDataException(2000, "kein Zugriff");
        JSONObject w = new JSONObject();
        if (da.contains(aktiv)) {
            Float k = wert(h, DataType.ActivitySummaryType.TOTAL_ACTIVE_CALORIES_BURNED, tag), g = wert(h, DataType.ActivitySummaryType.TOTAL_CALORIES_BURNED, tag), m = wert(h, DataType.ActivitySummaryType.TOTAL_DISTANCE, tag);
            Duration z = wert(h, DataType.ActivitySummaryType.TOTAL_ACTIVE_TIME, tag);
            if (k != null) w.put("aktivkalorien", Math.round(k));
            if (g != null) w.put("gesamtkalorien", Math.round(g));
            if (z != null) w.put("aktivzeit", z.toMinutes());
            if (m != null) w.put("distanz", Math.round(m / 10) / 100.0); // Meter in Kilometer
        }
        if (da.contains(schritte)) {
            Long s = wert(h, DataType.StepsType.TOTAL, tag);
            if (s != null) w.put("schritte", s);
        }
        return w;
    }

    private static <T> T wert(HealthDataStore h, AggregateOperation<T, AggregateRequest.LocalTimeBuilder<T>> was, LocalDate tag) throws Exception {
        AggregateRequest<T> r = was.getRequestBuilder().setLocalTimeFilter(LocalTimeFilter.of(tag.atStartOfDay(), tag.plusDays(1).atStartOfDay())).build();
        List<AggregatedData<T>> l = h.aggregateDataAsync(r).get(20, TimeUnit.SECONDS).getDataList();
        return l.isEmpty() ? null : l.get(0).getValue();
    }

    private static HealthDataException fehler(Throwable t) {
        for (Throwable x = t; x != null; x = x.getCause()) if (x instanceof HealthDataException) return (HealthDataException) x;
        return null;
    }

    @Override boolean loesen(Activity a, Throwable t) {
        HealthDataException e = fehler(t);
        if (!(e instanceof ResolvablePlatformException) || !((ResolvablePlatformException) e).getHasResolution()) return false;
        ((ResolvablePlatformException) e).resolve(a);
        return true;
    }

    @Override String grund(Throwable t) {
        HealthDataException e = fehler(t);
        int n = e == null || e.getErrorCode() == null ? 0 : e.getErrorCode();
        switch (n) {
            case 2000: return "Samsung Health erlaubt den Zugriff gerade nicht. Tippe auf „Trennen“ und verbinde neu.";
            case 2003: return "In Samsung Health fehlt noch der Entwicklermodus:\n\n1. Samsung Health öffnen, oben auf die drei Punkte, dann „Einstellungen“ und „Info zu Samsung Health“.\n2. Zehnmal schnell auf die Versionsnummer tippen.\n3. „Developer mode (Samsung Health Data SDK)“ öffnen und „Developer Mode for Data Read“ einschalten.\n\nDanach hier noch einmal verbinden.";
            case 2005: return "Mit einem Kinderkonto gibt Samsung Health keine Daten weiter.";
            case 3000: return "Samsung Health ist auf diesem Handy nicht installiert.";
            case 3001: return "Samsung Health ist zu alt. Aktualisiere es im Galaxy Store oder Play Store.";
            case 3002: return "Samsung Health ist auf diesem Handy deaktiviert.";
            case 3003: return "Öffne Samsung Health einmal und schließe dort die Einrichtung ab.";
            default: return "Samsung Health hat nicht geantwortet" + (n > 0 ? " (Fehler " + n + ")" : " (" + t.getClass().getSimpleName() + ")") + ". Versuch es später noch einmal.";
        }
    }
}
