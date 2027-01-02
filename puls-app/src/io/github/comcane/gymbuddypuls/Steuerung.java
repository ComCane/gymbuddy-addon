package io.github.comcane.gymbuddypuls;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;

/** gymbuddypuls://start, stopp, umschalten, einrichten?u=Adresse und samsung?u=Adresse. */
public class Steuerung extends Activity {
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Uri u = getIntent().getData();
        String was = u == null || u.getHost() == null ? "" : u.getHost();
        if (was.equals("test") && Puls.testfassung(this)) {
            Puls.daten(this).edit().putBoolean("test", true).putString("band", "00:00:00:00:00:00").putString("bandname", "Testband").putString("adresse", u.getQueryParameter("u")).commit();
        } else if (was.equals("stest") && Puls.testfassung(this)) {
            Puls.daten(this).edit().putBoolean("stest", true).putBoolean("samsung", false).commit();
            startActivity(new Intent(this, HauptSeite.class).putExtra("adresse", u.getQueryParameter("u")).putExtra("samsung", true).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (was.equals("einrichten") || was.equals("samsung")) {
            startActivity(new Intent(this, HauptSeite.class).putExtra("adresse", u.getQueryParameter("u")).putExtra("samsung", was.equals("samsung")).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        } else if (was.equals("stopp") || was.equals("umschalten") && Dienst.laeuft) {
            Puls.stopp(this);
        } else if ((was.equals("start") || was.equals("umschalten")) && !Puls.start(this)) {
            startActivity(new Intent(this, HauptSeite.class).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        }
        finish();
    }
}
