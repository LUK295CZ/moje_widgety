# moje_widgety

Widgety mých aplikací pro panel widgetů a zamykací obrazovku Windows 11.

Stránka: https://luk295cz.github.io/moje_widgety/

- `manifest.json` – seznam widgetů
- `widgets/*.json` – vzhled widgetů (Adaptive Cards)
- `data/*.json` – data, která každé ráno zapisují naplánované úlohy
- `sw.js` – obnovuje widgety

## Jak přidat widget pro novou aplikaci
1. Vytvořit `widgets/<nazev>.json` a `data/<nazev>.json`.
2. Přidat položku do `widgets` v `manifest.json` a do `APPS` v `sw.js`.
3. Naplánovaná úloha aplikace zapisuje `data/<nazev>.json`.
