package cz.luk295.mojewidgety;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.widget.RemoteViews;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

/** Společný základ: stáhne textový soubor z GitHub Pages a zobrazí ho ve widgetu. */
public abstract class ZakladWidget extends AppWidgetProvider {

    static final String ADRESA = "https://luk295cz.github.io/moje_widgety/data/";
    static final String AKCE_OBNOVIT = "cz.luk295.mojewidgety.OBNOVIT";

    /** Název souboru v data/, např. "benzin.txt". */
    abstract String soubor();
    abstract String titulek();
    abstract int barva();
    /** Odkaz na aplikaci, která se otevře klepnutím na titulek. */
    abstract String aplikace();

    @Override
    public void onUpdate(Context ctx, AppWidgetManager mgr, int[] ids) {
        obnov(ctx, mgr, ids);
    }

    @Override
    public void onReceive(Context ctx, Intent intent) {
        super.onReceive(ctx, intent);
        if (AKCE_OBNOVIT.equals(intent.getAction())) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(ctx);
            int[] ids = mgr.getAppWidgetIds(new ComponentName(ctx, getClass()));
            obnov(ctx, mgr, ids);
        }
    }

    private void obnov(Context ctx, AppWidgetManager mgr, int[] ids) {
        if (ids == null || ids.length == 0) return;
        final PendingResult pr = goAsync();
        final Context app = ctx.getApplicationContext();
        new Thread(() -> {
            String text;
            try {
                text = stahni(ADRESA + soubor() + "?t=" + System.currentTimeMillis());
            } catch (Exception e) {
                text = "Data se nepodařilo načíst. Zkontroluj internet a klepni na ⟳.";
            }
            for (int id : ids) mgr.updateAppWidget(id, pohled(app, text));
            pr.finish();
        }).start();
    }

    private RemoteViews pohled(Context ctx, String text) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget);
        v.setTextViewText(R.id.titulek, titulek());
        v.setTextViewText(R.id.text, text);
        v.setInt(R.id.pruh, "setBackgroundColor", barva());

        Intent obnovit = new Intent(ctx, getClass()).setAction(AKCE_OBNOVIT);
        PendingIntent piObnovit = PendingIntent.getBroadcast(ctx, getClass().getName().hashCode(),
                obnovit, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.obnovit, piObnovit);
        v.setOnClickPendingIntent(R.id.text, piObnovit);

        Intent otevrit = new Intent(Intent.ACTION_VIEW, Uri.parse(aplikace()));
        PendingIntent piOtevrit = PendingIntent.getActivity(ctx, getClass().getName().hashCode() + 1,
                otevrit, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.titulek, piOtevrit);
        return v;
    }

    private static String stahni(String adresa) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(adresa).openConnection();
        c.setConnectTimeout(8000);
        c.setReadTimeout(8000);
        c.setUseCaches(false);
        try (BufferedReader r = new BufferedReader(new InputStreamReader(c.getInputStream(), StandardCharsets.UTF_8))) {
            StringBuilder sb = new StringBuilder();
            String radek;
            boolean prvni = true;
            while ((radek = r.readLine()) != null) {
                if (prvni) { prvni = false; continue; } // první řádek je nadpis, ten je v titulku
                if (sb.length() > 0) sb.append('\n');
                sb.append(radek);
            }
            return sb.toString().trim();
        } finally {
            c.disconnect();
        }
    }
}
