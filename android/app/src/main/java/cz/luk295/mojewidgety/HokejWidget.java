package cz.luk295.mojewidgety;

import org.json.JSONArray;
import org.json.JSONObject;

public class HokejWidget extends ZakladWidget {
    @Override String soubor() { return "hokej.json"; }
    @Override String titulek() { return "🏒 Češi na ledě"; }
    @Override int barva() { return 0xFF1F6FB8; }
    @Override String aplikace() { return "https://claude.ai/artifact/Uou5mngKUkn2VVX1NTEc8X"; }

    @Override String text(JSONObject d) {
        StringBuilder sb = new StringBuilder(d.optString("headline"));
        JSONArray games = d.optJSONArray("games");
        for (int i = 0; games != null && i < games.length(); i++) {
            JSONObject g = games.optJSONObject(i);
            if (g == null) continue;
            sb.append('\n').append(g.optString("score"));
            if (!g.optString("czechs").isEmpty()) sb.append(" – ").append(g.optString("czechs"));
        }
        String dal = d.optString("next");
        if (!dal.isEmpty() && !dal.equals("–")) sb.append("\nDál: ").append(dal);
        sb.append('\n').append(d.optString("period")).append(" · aktualizováno ").append(d.optString("updated"));
        return sb.toString();
    }
}
