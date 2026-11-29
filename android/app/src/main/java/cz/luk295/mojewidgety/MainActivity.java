package cz.luk295.mojewidgety;

import android.app.Activity;
import android.os.Bundle;
import android.widget.ScrollView;
import android.widget.TextView;

public class MainActivity extends Activity {
    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        TextView t = new TextView(this);
        int p = (int) (24 * getResources().getDisplayMetrics().density);
        t.setPadding(p, p, p, p);
        t.setTextSize(17);
        t.setText("Moje widgety\n\n"
                + "Tahle aplikace jen poskytuje widgety. Přidáš je takhle:\n\n"
                + "Zamykací obrazovka: Good Lock › LockStar › App Widgets › Moje widgety.\n\n"
                + "Domovská obrazovka: podrž prst na ploše › Widgety › Moje widgety.\n\n"
                + "Klepnutím na text nebo ⟳ widget obnovíš, klepnutím na nadpis otevřeš celou aplikaci.");
        ScrollView s = new ScrollView(this);
        s.addView(t);
        setContentView(s);
    }
}
