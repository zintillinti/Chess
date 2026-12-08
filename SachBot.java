import java.util.List;

public class SachBot {

    private static final int[][] PESIAK_TABULKA = {
        { 0,  0,  0,  0,  0,  0,  0,  0},
        {50, 50, 50, 50, 50, 50, 50, 50},
        {10, 10, 20, 30, 30, 20, 10, 10},
        { 5,  5, 10, 25, 25, 10,  5,  5},
        { 0,  0,  0, 20, 20,  0,  0,  0},
        { 5, -5,-10,  0,  0,-10, -5,  5},
        { 5, 10, 10,-20,-20, 10, 10,  5},
        { 0,  0,  0,  0,  0,  0,  0,  0}
    };

    private static final int[][] JAZDEC_TABULKA = {
        {-50,-40,-30,-30,-30,-30,-40,-50},
        {-40,-20,  0,  0,  0,  0,-20,-40},
        {-30,  0, 10, 15, 15, 10,  0,-30},
        {-30,  5, 15, 20, 20, 15,  5,-30},
        {-30,  0, 15, 20, 20, 15,  0,-30},
        {-30,  5, 10, 15, 15, 10,  5,-30},
        {-40,-20,  0,  5,  5,  0,-20,-40},
        {-50,-40,-30,-30,-30,-30,-40,-50}
    };

    private static final int[][] STRELEC_TABULKA = {
        {-20,-10,-10,-10,-10,-10,-10,-20},
        {-10,  0,  0,  0,  0,  0,  0,-10},
        {-10,  0,  5, 10, 10,  5,  0,-10},
        {-10,  5,  5, 10, 10,  5,  5,-10},
        {-10,  0, 10, 10, 10, 10,  0,-10},
        {-10, 10, 10, 10, 10, 10, 10,-10},
        {-10,  5,  0,  0,  0,  0,  5,-10},
        {-20,-10,-10,-10,-10,-10,-10,-20}
    };

    private static final int[][] VEZA_TABULKA = {
        { 0,  0,  0,  0,  0,  0,  0,  0},
        { 5, 10, 10, 10, 10, 10, 10,  5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        {-5,  0,  0,  0,  0,  0,  0, -5},
        { 0,  0,  0,  5,  5,  0,  0,  0}
    };

    private static final int[][] DAMA_TABULKA = {
        {-20,-10,-10, -5, -5,-10,-10,-20},
        {-10,  0,  0,  0,  0,  0,  0,-10},
        {-10,  0,  5,  5,  5,  5,  0,-10},
        { -5,  0,  5,  5,  5,  5,  0, -5},
        {  0,  0,  5,  5,  5,  5,  0, -5},
        {-10,  5,  5,  5,  5,  5,  0,-10},
        {-10,  0,  5,  0,  0,  0,  0,-10},
        {-20,-10,-10, -5, -5,-10,-10,-20}
    };

    private static final int[][] KRAL_TABULKA = {
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-30,-40,-40,-50,-50,-40,-40,-30},
        {-20,-30,-30,-40,-40,-30,-30,-20},
        {-10,-20,-20,-20,-20,-20,-20,-10},
        { 20, 20,  0,  0,  0,  0, 20, 20},
        { 20, 30, 10,  0,  0, 10, 30, 20}
    };

    public Tah najdiNajlepsiTah(Sachovnica sachovnica, int hlbka) {
        Farba botFarba = sachovnica.getNaTahu();
        List<Tah> tahy = sachovnica.dajVsetkyLegalneTahy(botFarba);
        if (tahy.isEmpty()) return null;

        zoradTahy(tahy);

        Tah najlepsiTah = tahy.get(0);
        int najlepsiaHodnota = Integer.MIN_VALUE + 1;
        int alpha = Integer.MIN_VALUE + 1;
        int beta = Integer.MAX_VALUE - 1;

        for (Tah tah : tahy) {
            Sachovnica kopia = sachovnica.kopia();
            kopia.vykonajTah(tah);
            int hodnota = -negamax(kopia, hlbka - 1, -beta, -alpha, botFarba.opacna());
            if (hodnota > najlepsiaHodnota) {
                najlepsiaHodnota = hodnota;
                najlepsiTah = tah;
            }
            if (hodnota > alpha) {
                alpha = hodnota;
            }
        }
        return najlepsiTah;
    }

    private int negamax(Sachovnica s, int hlbka, int alpha, int beta, Farba naTahu) {
        List<Tah> tahy = s.dajVsetkyLegalneTahy(naTahu);
        if (tahy.isEmpty()) {
            if (s.jeKralVSachu(naTahu)) {
                return -100000 - hlbka * 100;
            }
            return 0; // Pat
        }
        if (hlbka == 0) {
            return hodnotPoziciu(s, naTahu);
        }

        zoradTahy(tahy);
        int maxHodnota = Integer.MIN_VALUE + 1;

        for (Tah tah : tahy) {
            Sachovnica kopia = s.kopia();
            kopia.vykonajTah(tah);
            int hodnota = -negamax(kopia, hlbka - 1, -beta, -alpha, naTahu.opacna());
            if (hodnota > maxHodnota) {
                maxHodnota = hodnota;
            }
            if (hodnota > alpha) {
                alpha = hodnota;
            }
            if (alpha >= beta) {
                break;
            }
        }
        return maxHodnota;
    }

    private void zoradTahy(List<Tah> tahy) {
        tahy.sort((a, b) -> {
            int hodnotaA = (a.chytenaFigurka != null ? a.chytenaFigurka.getTyp().getHodnota() * 10 : 0)
                    + (a.premenaNa != null ? 80 : 0);
            int hodnotaB = (b.chytenaFigurka != null ? b.chytenaFigurka.getTyp().getHodnota() * 10 : 0)
                    + (b.premenaNa != null ? 80 : 0);
            return Integer.compare(hodnotaB, hodnotaA);
        });
    }

    private int hodnotPoziciu(Sachovnica s, Farba pohladFarby) {
        int celkovoBiela = 0;
        int celkovoCierna = 0;

        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 8; c++) {
                Figurka f = s.getFigurka(r, c);
                if (f == null) continue;

                int zaklad = switch (f.getTyp()) {
                    case PESIAK -> 100;
                    case JAZDEC -> 320;
                    case STRELEC -> 330;
                    case VEZA -> 500;
                    case DAMA -> 900;
                    case KRAL -> 20000;
                };

                int tabR = (f.getFarba() == Farba.BIELA) ? r : (7 - r);
                int pozicnyBonus = switch (f.getTyp()) {
                    case PESIAK -> PESIAK_TABULKA[tabR][c];
                    case JAZDEC -> JAZDEC_TABULKA[tabR][c];
                    case STRELEC -> STRELEC_TABULKA[tabR][c];
                    case VEZA -> VEZA_TABULKA[tabR][c];
                    case DAMA -> DAMA_TABULKA[tabR][c];
                    case KRAL -> KRAL_TABULKA[tabR][c];
                };

                if (f.getFarba() == Farba.BIELA) {
                    celkovoBiela += zaklad + pozicnyBonus;
                } else {
                    celkovoCierna += zaklad + pozicnyBonus;
                }
            }
        }

        int rozdiel = celkovoBiela - celkovoCierna;
        return (pohladFarby == Farba.BIELA) ? rozdiel : -rozdiel;
    }
}