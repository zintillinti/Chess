public enum TypFigurky {
    PESIAK(1, "♙", "♟"),
    JAZDEC(3, "♘", "♞"),
    STRELEC(3, "♗", "♝"),
    VEZA(5, "♖", "♜"),
    DAMA(9, "♕", "♛"),
    KRAL(0, "♔", "♚");

    private final int hodnota;
    private final String bielySymbol;
    private final String ciernySymbol;

    TypFigurky(int hodnota, String bielySymbol, String ciernySymbol) {
        this.hodnota = hodnota;
        this.bielySymbol = bielySymbol;
        this.ciernySymbol = ciernySymbol;
    }

    public int getHodnota() {
        return hodnota;
    }

    public String getSymbol(Farba farba) {
        return farba == Farba.BIELA ? bielySymbol : ciernySymbol;
    }
}