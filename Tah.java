public class Tah {
    public final int zRiadku;
    public final int zStlpca;
    public final int doRiadku;
    public final int doStlpca;
    public final Figurka chytenaFigurka;
    public final boolean jeRosada;
    public final boolean jeEnPassant;
    public final TypFigurky premenaNa;

    public Tah(int zRiadku, int zStlpca, int doRiadku, int doStlpca, Figurka chytenaFigurka) {
        this(zRiadku, zStlpca, doRiadku, doStlpca, chytenaFigurka, false, false, null);
    }

    public Tah(int zRiadku, int zStlpca, int doRiadku, int doStlpca, Figurka chytenaFigurka,
               boolean jeRosada, boolean jeEnPassant, TypFigurky premenaNa) {
        this.zRiadku = zRiadku;
        this.zStlpca = zStlpca;
        this.doRiadku = doRiadku;
        this.doStlpca = doStlpca;
        this.chytenaFigurka = chytenaFigurka;
        this.jeRosada = jeRosada;
        this.jeEnPassant = jeEnPassant;
        this.premenaNa = premenaNa;
    }
}