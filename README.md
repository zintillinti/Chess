# Šach v Jave (Hráč vs. Bot)

Desktopová šachová hra naprogramovaná v jazyku **Java (Swing)** s kompletnými klasickými pravidlami šachu, počítaním skóre a umelou inteligenciou (botom) využívajúcou algoritmus **Negamax s Alpha-Beta orezávaním**.

---

## Funkcie a pravidlá hry

* **Klasické pravidlá šachu:**
  * Štandardný pohyb všetkých figúrok a blokovanie pohybu vlastnými alebo súperovými figúrkami.
  * Overovanie legálnosti ťahov (hra nedovolí ťah, po ktorom by vlastný kráľ zostal v šachu).
  * Automatická detekcia **šachu**, **šachmatu** a **patu** (remízy).
* **Špeciálne pravidlá:**
  * **Rošáda (malá aj veľká):** Vrátane kontroly, či sa kráľ ani veža ešte nepohli a či kráľ neprechádza cez ohrozené políčko.
  * **Branie mimochodom (En Passant):** Možnosť vziať súperovho pešiaka bezprostredne po jeho dvojkroku zo základného postavenia.
  * **Premena pešiaka:** Po dosiahnutí posledného radu si hráč v dialógovom okne vyberie novú figúrku (Dáma, Veža, Strelec alebo Jazdec).
* **Počítanie skóre a materiálu:**
  * Klasické bodové ohodnotenie vyhodených figúrok: Pešiak (`1`), Jazdec (`3`), Strelec (`3`), Veža (`5`), Dáma (`9`).
  * Priebežné zobrazenie skóre oboch hráčov, aktuálnej materiálovej výhody a zoznamu vyhodených figúrok.
* **Šachový bot (AI):**
  * Rozhodovanie pomocou algoritmu **Negamax s Alpha-Beta orezávaním** a zoradením ťahov.
  * Hodnotenie pozície kombinuje materiálovú hodnotu figúrok a pozičné tabuľky (*Piece-Square Tables*) pre kontrolu stredu, vývin figúrok a bezpečie kráľa.
  * Tri úrovne obtiažnosti podľa hĺbky prepočtu: **Ľahký** (hĺbka 1), **Stredný** (hĺbka 2) a **Ťažký** (hĺbka 3).
  * Výpočet prebieha na pozadí cez `SwingWorker`, takže grafické rozhranie počas premýšľania bota nezamŕza.

---

## Štruktúra projektu

| Súbor | Popis |
| :--- | :--- |
| `Main.java` | Vstupný bod aplikácie, spúšťa grafické rozhranie na vlákne Swing EDT. |
| `SachGUI.java` | Grafické používateľské rozhranie (hracia plocha 8×8, informačný panel, voľba obtiažnosti, reštart hry). |
| `Sachovnica.java` | Herná logika, stav šachovnice, generovanie legálnych ťahov, kontrola šachu/šachmatu/patu a počítanie skóre. |
| `SachBot.java` | Implementácia umelej inteligencie (Negamax, Alpha-Beta orezávanie a pozičné hodnotenie). |
| `Figurka.java` | Reprezentácia jednej figúrky na šachovnici (typ, farba, stav prvého pohybu). |
| `TypFigurky.java` | Enum definujúci typy figúrok, ich bodovú hodnotu a Unicode symboly. |
| `Farba.java` | Enum reprezentujúci farbu hráča (`BIELA`, `CIERNA`). |
| `Tah.java` | Dátový model jedného ťahu vrátane príznakov pre rošádu, en passant a premenu pešiaka. |

---

## Požiadavky a spustenie

### Požiadavky
* **Java JDK 14 alebo novší** (kód využíva moderný zápis `switch` výrazov).
* **Visual Studio Code** s rozšírením *Extension Pack for Java* (alebo ľubovoľné Java IDE / príkazový riadok).

### Spustenie vo Visual Studio Code
1. Otvor priečinok s projektom v VS Code (`File` → `Open Folder...`).
2. Otvor súbor `Main.java`.
3. Klikni na tlačidlo **Run** priamo nad metódou `main` (alebo stlač `F5`).

### Spustenie cez terminál
V priečinku so zdrojovými súbormi `.java` spusti:
```bash
javac -encoding UTF-8 *.java
java Main
