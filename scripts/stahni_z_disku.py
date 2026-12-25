"""Stáhne nejnovější datové soubory widgetů z veřejné složky na Google Disku do data/.

Ranní úlohy v Claude nahrávají do složky soubory pojmenované <widget>-YYYYMMDD-HHMM.json.
Pro každý widget se vezme soubor s nejvyšším názvem (= nejnovější).
"""
import json
import re
import sys
import urllib.request

SLOZKA = "1dtonkj8Bcn9zlCH5ufnMqhvrhZlFuiwc"
WIDGETY = {  # widget -> klíče, které musí soubor obsahovat
    "benzin": ["date", "rows", "updated"],
    "hokej": ["headline", "games", "updated"],
    "gta": ["title", "lines", "updated"],
}
UA = {"User-Agent": "Mozilla/5.0 (moje_widgety sync)"}


def nacti(url):
    with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=30) as r:
        return r.read().decode("utf-8")


html = nacti(f"https://drive.google.com/embeddedfolderview?id={SLOZKA}")
soubory = re.findall(r'id="entry-([\w-]+)".*?class="flip-entry-title">([^<]+)<', html, re.S)
print("Ve složce:", [t for _, t in soubory])
if not soubory:
    sys.exit("Ve složce na Disku nejsou žádné soubory (nebo se změnil formát stránky).")

zmena = False
for widget, klice in WIDGETY.items():
    vhodne = sorted((t.strip(), i) for i, t in soubory
                    if re.fullmatch(rf"{widget}-\d{{8}}-\d{{4}}\.json", t.strip()))
    if not vhodne:
        print(f"{widget}: žádný soubor")
        continue
    nazev, fid = vhodne[-1]
    text = nacti(f"https://drive.google.com/uc?export=download&id={fid}")
    data = json.loads(text)
    chybi = [k for k in klice if k not in data]
    if chybi:
        print(f"{widget}: {nazev} nemá {chybi}, přeskakuji")
        continue
    cil = f"data/{widget}.json"
    novy = json.dumps(data, ensure_ascii=False, indent=1) + "\n"
    try:
        stary = open(cil, encoding="utf-8").read()
    except FileNotFoundError:
        stary = ""
    if novy != stary:
        open(cil, "w", encoding="utf-8").write(novy)
        print(f"{widget}: aktualizováno z {nazev}")
        zmena = True
    else:
        print(f"{widget}: beze změny ({nazev})")

open("zmena.txt", "w").write("ano" if zmena else "ne")
