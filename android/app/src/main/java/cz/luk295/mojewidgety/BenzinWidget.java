package cz.luk295.mojewidgety;

import org.json.JSONArray;
import org.json.JSONObject;

public class BenzinWidget extends ZakladWidget {
    @Override String soubor() { return "benzin.json"; }
    @Override String titulek() { return "⛽ Benzín dnes"; }
    @Override int barva() { return 0xFFF28C00; }
    @Override String aplikace() { return "https://claude.ai/artifact/BXjH8tgMzQN6gMwv96KJPS"; }

    @Override String text(JSONObject d) {
        StringBuilder sb = new StringBuilder(d.optString("date"));
        JSONArray rows = d.optJSONArray("rows");
        for (int i = 0; rows != null && i < rows.length(); i++) {
            JSONObject r = rows.optJSONObject(i);
            if (r == null) continue;
            sb.append('\n').append(r.optString("name")).append(":  ").append(r.optString("price")).append(" Kč");
            String chg = r.optString("chg");
            if (!chg.isEmpty()) sb.append("  (").append(chg).append(')');
        }
        if (!d.optString("tip").isEmpty()) sb.append('\n').append(d.optString("tip"));
        sb.append("\naktualizováno ").append(d.optString("updated"));
        return sb.toString();
    }
}
