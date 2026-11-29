package cz.luk295.mojewidgety;

public class BenzinWidget extends ZakladWidget {
    @Override String soubor() { return "benzin.txt"; }
    @Override String titulek() { return "⛽ Benzín dnes"; }
    @Override int barva() { return 0xFFF28C00; }
    @Override String aplikace() { return "https://claude.ai/artifact/BXjH8tgMzQN6gMwv96KJPS"; }
}
