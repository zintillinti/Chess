import java.util.ArrayList;
import java.util.List;

public class Sachovnica {
    private final Figurka[][] pole = new Figurka[8][8];
    private Farba naTahu = Farba.BIELA;
    private Tah poslednyTah = null;
    private int skoreBiela = 0;
    private int skoreCierna = 0;
    private final List<Figurka> chyteneBielou = new ArrayList<>();
    private final List<Figurka> chyteneCiernou = new ArrayList<>();

    public Sachovnica() {
        inicializujSachovnicu();
    }

    private Sachovnica(boolean prazdna) {
        // Pomocný konštruktor pre hlbokú kópiu
    }

    public void inicializujSachovnicu() {
        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                pole[r][s] = null;
            }
        }
        naTahu = Farba.BIELA;
        poslednyTah = null;
        skoreBiela = 0;
        skoreCierna = 0;
        chyteneBielou.clear();
        chyteneCiernou.clear();

        TypFigurky[] zadnyRad = {
            TypFigurky.VEZA, TypFigurky.JAZDEC, TypFigurky.STRELEC, TypFigurky.DAMA,
            TypFigurky.KRAL, TypFigurky.STRELEC, TypFigurky.JAZDEC, TypFigurky.VEZA
        };

        for (int s = 0; s < 8; s++) {
            pole[0][s] = new Figurka(zadnyRad[s], Farba.CIERNA);
            pole[1][s] = new Figurka(TypFigurky.PESIAK, Farba.CIERNA);
            pole[6][s] = new Figurka(TypFigurky.PESIAK, Farba.BIELA);
            pole[7][s] = new Figurka(zadnyRad[s], Farba.BIELA);
        }
    }

    public Sachovnica kopia() {
        Sachovnica nova = new Sachovnica(true);
        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                Figurka f = this.pole[r][s];
                if (f != null) {
                    nova.pole[r][s] = new Figurka(f.getTyp(), f.getFarba(), f.jePohlaSa());
                }
            }
        }
        nova.naTahu = this.naTahu;
        nova.poslednyTah = this.poslednyTah;
        nova.skoreBiela = this.skoreBiela;
        nova.skoreCierna = this.skoreCierna;
        nova.chyteneBielou.addAll(this.chyteneBielou);
        nova.chyteneCiernou.addAll(this.chyteneCiernou);
        return nova;
    }

    public Figurka getFigurka(int r, int s) {
        if (!jeNaSachovnici(r, s)) return null;
        return pole[r][s];
    }

    public Farba getNaTahu() {
        return naTahu;
    }

    public int getSkoreBiela() {
        return skoreBiela;
    }

    public int getSkoreCierna() {
        return skoreCierna;
    }

    public List<Figurka> getChyteneBielou() {
        return chyteneBielou;
    }

    public List<Figurka> getChyteneCiernou() {
        return chyteneCiernou;
    }

    public boolean jeNaSachovnici(int r, int s) {
        return r >= 0 && r < 8 && s >= 0 && s < 8;
    }

    public void vykonajTah(Tah tah) {
        Figurka pohybujuca = pole[tah.zRiadku][tah.zStlpca];
        if (pohybujuca == null) return;

        Figurka cielova = pole[tah.doRiadku][tah.doStlpca];

        // Branie mimochodom (En Passant)
        if (tah.jeEnPassant) {
            Figurka chytenyPesiak = pole[tah.zRiadku][tah.doStlpca];
            pole[tah.zRiadku][tah.doStlpca] = null;
            zaznamenajChytenu(pohybujuca.getFarba(), chytenyPesiak);
        } else if (cielova != null) {
            zaznamenajChytenu(pohybujuca.getFarba(), cielova);
        }

        // Premena pešiaka
        if (tah.premenaNa != null) {
            Figurka novaFigurka = new Figurka(tah.premenaNa, pohybujuca.getFarba(), true);
            pole[tah.doRiadku][tah.doStlpca] = novaFigurka;
        } else {
            pole[tah.doRiadku][tah.doStlpca] = pohybujuca;
            pohybujuca.setPohlaSa(true);
        }
        pole[tah.zRiadku][tah.zStlpca] = null;

        // Rošáda - presun veže
        if (tah.jeRosada) {
            int riadok = tah.zRiadku;
            if (tah.doStlpca == 6) { // Malá rošáda
                Figurka veza = pole[riadok][7];
                pole[riadok][5] = veza;
                pole[riadok][7] = null;
                if (veza != null) veza.setPohlaSa(true);
            } else if (tah.doStlpca == 2) { // Veľká rošáda
                Figurka veza = pole[riadok][0];
                pole[riadok][3] = veza;
                pole[riadok][0] = null;
                if (veza != null) veza.setPohlaSa(true);
            }
        }

        poslednyTah = tah;
        naTahu = naTahu.opacna();
    }

    private void zaznamenajChytenu(Farba ktoChytil, Figurka chytena) {
        if (chytena == null) return;
        if (ktoChytil == Farba.BIELA) {
            skoreBiela += chytena.getTyp().getHodnota();
            chyteneBielou.add(chytena);
        } else {
            skoreCierna += chytena.getTyp().getHodnota();
            chyteneCiernou.add(chytena);
        }
    }

    public List<Tah> dajVsetkyLegalneTahy(Farba farba) {
        List<Tah> legalne = new ArrayList<>();
        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                Figurka f = pole[r][s];
                if (f != null && f.getFarba() == farba) {
                    for (Tah tah : dajPseudoLegalneTahy(r, s)) {
                        Sachovnica test = this.kopia();
                        test.vykonajTah(tah);
                        if (!test.jeKralVSachu(farba)) {
                            legalne.add(tah);
                        }
                    }
                }
            }
        }
        return legalne;
    }

    public boolean jeKralVSachu(Farba farbaKrala) {
        for (int r = 0; r < 8; r++) {
            for (int s = 0; s < 8; s++) {
                Figurka f = pole[r][s];
                if (f != null && f.getFarba() == farbaKrala && f.getTyp() == TypFigurky.KRAL) {
                    return jePolickoOhrozene(r, s, farbaKrala.opacna());
                }
            }
        }
        return false;
    }

    public boolean jeSachmat(Farba farba) {
        return jeKralVSachu(farba) && dajVsetkyLegalneTahy(farba).isEmpty();
    }

    public boolean jePat(Farba farba) {
        return !jeKralVSachu(farba) && dajVsetkyLegalneTahy(farba).isEmpty();
    }

    public boolean jePolickoOhrozene(int r, int s, Farba utocnik) {
        // Útok pešiakom
        int smerPesiaka = (utocnik == Farba.BIELA) ? 1 : -1;
        int[] stlpcePesiaka = {s - 1, s + 1};
        for (int sp : stlpcePesiaka) {
            Figurka f = getFigurka(r + smerPesiaka, sp);
            if (f != null && f.getFarba() == utocnik && f.getTyp() == TypFigurky.PESIAK) {
                return true;
            }
        }

        // Útok jazdcom
        int[][] skokyJazdca = {
            {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2},
            {1, -2}, {1, 2}, {2, -1}, {2, 1}
        };
        for (int[] skok : skokyJazdca) {
            Figurka f = getFigurka(r + skok[0], s + skok[1]);
            if (f != null && f.getFarba() == utocnik && f.getTyp() == TypFigurky.JAZDEC) {
                return true;
            }
        }

        // Útok kráľom
        for (int dr = -1; dr <= 1; dr++) {
            for (int ds = -1; ds <= 1; ds++) {
                if (dr == 0 && ds == 0) continue;
                Figurka f = getFigurka(r + dr, s + ds);
                if (f != null && f.getFarba() == utocnik && f.getTyp() == TypFigurky.KRAL) {
                    return true;
                }
            }
        }

        // Ortogonálne smery (Veža, Dáma)
        int[][] rovneSmery = {{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
        for (int[] smer : rovneSmery) {
            int nr = r + smer[0];
            int ns = s + smer[1];
            while (jeNaSachovnici(nr, ns)) {
                Figurka f = pole[nr][ns];
                if (f != null) {
                    if (f.getFarba() == utocnik &&
                        (f.getTyp() == TypFigurky.VEZA || f.getTyp() == TypFigurky.DAMA)) {
                        return true;
                    }
                    break;
                }
                nr += smer[0];
                ns += smer[1];
            }
        }

        // Diagonálne smery (Strelec, Dáma)
        int[][] sikmeSmery = {{-1, -1}, {-1, 1}, {1, -1}, {1, 1}};
        for (int[] smer : sikmeSmery) {
            int nr = r + smer[0];
            int ns = s + smer[1];
            while (jeNaSachovnici(nr, ns)) {
                Figurka f = pole[nr][ns];
                if (f != null) {
                    if (f.getFarba() == utocnik &&
                        (f.getTyp() == TypFigurky.STRELEC || f.getTyp() == TypFigurky.DAMA)) {
                        return true;
                    }
                    break;
                }
                nr += smer[0];
                ns += smer[1];
            }
        }

        return false;
    }

    private List<Tah> dajPseudoLegalneTahy(int r, int s) {
        List<Tah> tahy = new ArrayList<>();
        Figurka f = pole[r][s];
        if (f == null) return tahy;

        Farba farba = f.getFarba();
        switch (f.getTyp()) {
            case PESIAK -> generujTahyPesiaka(r, s, farba, tahy);
            case JAZDEC -> generujSkoky(r, s, farba, new int[][]{
                {-2, -1}, {-2, 1}, {-1, -2}, {-1, 2}, {1, -2}, {1, 2}, {2, -1}, {2, 1}
            }, tahy);
            case STRELEC -> generujPosuny(r, s, farba, new int[][]{
                {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
            }, tahy);
            case VEZA -> generujPosuny(r, s, farba, new int[][]{
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}
            }, tahy);
            case DAMA -> generujPosuny(r, s, farba, new int[][]{
                {-1, 0}, {1, 0}, {0, -1}, {0, 1}, {-1, -1}, {-1, 1}, {1, -1}, {1, 1}
            }, tahy);
            case KRAL -> generujTahyKrala(r, s, f, tahy);
        }
        return tahy;
    }

    private void generujTahyPesiaka(int r, int s, Farba farba, List<Tah> tahy) {
        int smer = (farba == Farba.BIELA) ? -1 : 1;
        int startRiadok = (farba == Farba.BIELA) ? 6 : 1;
        int premenaRiadok = (farba == Farba.BIELA) ? 0 : 7;

        // 1 krok dopredu
        int nr = r + smer;
        if (jeNaSachovnici(nr, s) && pole[nr][s] == null) {
            pridajTahPesiaka(r, s, nr, s, null, nr == premenaRiadok, tahy);

            // 2 kroky dopredu zo základného postavenia
            int nr2 = r + 2 * smer;
            if (r == startRiadok && pole[nr2][s] == null) {
                tahy.add(new Tah(r, s, nr2, s, null));
            }
        }

        // Branie šikmo + En Passant
        for (int ds : new int[]{-1, 1}) {
            int ns = s + ds;
            if (!jeNaSachovnici(nr, ns)) continue;

            Figurka ciel = pole[nr][ns];
            if (ciel != null && ciel.getFarba() != farba) {
                pridajTahPesiaka(r, s, nr, ns, ciel, nr == premenaRiadok, tahy);
            }

            // Kontrola En Passant
            if (poslednyTah != null) {
                Figurka sused = pole[r][ns];
                if (sused != null && sused.getFarba() != farba && sused.getTyp() == TypFigurky.PESIAK
                        && poslednyTah.doRiadku == r && poslednyTah.doStlpca == ns
                        && Math.abs(poslednyTah.zRiadku - poslednyTah.doRiadku) == 2) {
                    tahy.add(new Tah(r, s, nr, ns, sused, false, true, null));
                }
            }
        }
    }

    private void pridajTahPesiaka(int zR, int zS, int doR, int doS, Figurka chytena,
                                  boolean jePremena, List<Tah> tahy) {
        if (jePremena) {
            tahy.add(new Tah(zR, zS, doR, doS, chytena, false, false, TypFigurky.DAMA));
            tahy.add(new Tah(zR, zS, doR, doS, chytena, false, false, TypFigurky.VEZA));
            tahy.add(new Tah(zR, zS, doR, doS, chytena, false, false, TypFigurky.STRELEC));
            tahy.add(new Tah(zR, zS, doR, doS, chytena, false, false, TypFigurky.JAZDEC));
        } else {
            tahy.add(new Tah(zR, zS, doR, doS, chytena));
        }
    }

    private void generujSkoky(int r, int s, Farba farba, int[][] offsety, List<Tah> tahy) {
        for (int[] off : offsety) {
            int nr = r + off[0];
            int ns = s + off[1];
            if (!jeNaSachovnici(nr, ns)) continue;
            Figurka ciel = pole[nr][ns];
            if (ciel == null || ciel.getFarba() != farba) {
                tahy.add(new Tah(r, s, nr, ns, ciel));
            }
        }
    }

    private void generujPosuny(int r, int s, Farba farba, int[][] smery, List<Tah> tahy) {
        for (int[] smer : smery) {
            int nr = r + smer[0];
            int ns = s + smer[1];
            while (jeNaSachovnici(nr, ns)) {
                Figurka ciel = pole[nr][ns];
                if (ciel == null) {
                    tahy.add(new Tah(r, s, nr, ns, null));
                } else {
                    if (ciel.getFarba() != farba) {
                        tahy.add(new Tah(r, s, nr, ns, ciel));
                    }
                    break;
                }
                nr += smer[0];
                ns += smer[1];
            }
        }
    }

    private void generujTahyKrala(int r, int s, Figurka kral, List<Tah> tahy) {
        Farba farba = kral.getFarba();
        generujSkoky(r, s, farba, new int[][]{
            {-1, -1}, {-1, 0}, {-1, 1}, {0, -1}, {0, 1}, {1, -1}, {1, 0}, {1, 1}
        }, tahy);

        // Rošáda
        if (!kral.jePohlaSa() && s == 4 && !jePolickoOhrozene(r, 4, farba.opacna())) {
            // Malá rošáda (kráľovské krídlo)
            Figurka pravaVeza = pole[r][7];
            if (pravaVeza != null && pravaVeza.getTyp() == TypFigurky.VEZA
                    && pravaVeza.getFarba() == farba && !pravaVeza.jePohlaSa()) {
                if (pole[r][5] == null && pole[r][6] == null
                        && !jePolickoOhrozene(r, 5, farba.opacna())
                        && !jePolickoOhrozene(r, 6, farba.opacna())) {
                    tahy.add(new Tah(r, 4, r, 6, null, true, false, null));
                }
            }

            // Veľká rošáda (dámske krídlo)
            Figurka lavaVeza = pole[r][0];
            if (lavaVeza != null && lavaVeza.getTyp() == TypFigurky.VEZA
                    && lavaVeza.getFarba() == farba && !lavaVeza.jePohlaSa()) {
                if (pole[r][1] == null && pole[r][2] == null && pole[r][3] == null
                        && !jePolickoOhrozene(r, 3, farba.opacna())
                        && !jePolickoOhrozene(r, 2, farba.opacna())) {
                    tahy.add(new Tah(r, 4, r, 2, null, true, false, null));
                }
            }
        }
    }
}