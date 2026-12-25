package cz.luk295.mojewidgety;

import org.json.JSONArray;
import org.json.JSONObject;

public class GtaWidget extends ZakladWidget {
    @Override String soubor() { return "gta.json"; }
    @Override String titulek() { return "🎮 GTA Online týden"; }
    @Override int barva() { return 0xFF2E8B3A; }
    @Override String aplikace() { return "https://claude.ai/artifact/TD7gjfvdafNRfyQd5BkUEB"; }

    @Override String text(JSONObject d) {
        StringBuilder sb = new StringBuilder(d.optString("title"));
        if (!d.optString("period").isEmpty()) sb.append(" · ").append(d.optString("period"));
        if (!d.optString("challenge").isEmpty()) sb.append('\n').append(d.optString("challenge"));
        JSONArray lines = d.optJSONArray("lines");
        for (int i = 0; lines != null && i < lines.length(); i++) {
            JSONObject l = lines.optJSONObject(i);
            if (l != null) sb.append('\n').append(l.optString("m")).append("  ").append(l.optString("t"));
        }
        if (!d.optString("extra").isEmpty()) sb.append('\n').append(d.optString("extra"));
        if (!d.optString("next").isEmpty()) sb.append('\n').append(d.optString("next"));
        sb.append("\naktualizováno ").append(d.optString("updated"));
        return sb.toString();
    }
}
