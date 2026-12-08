public class Figurka {
    private final TypFigurky typ;
    private final Farba farba;
    private boolean pohlaSa;

    public Figurka(TypFigurky typ, Farba farba) {
        this(typ, farba, false);
    }

    public Figurka(TypFigurky typ, Farba farba, boolean pohlaSa) {
        this.typ = typ;
        this.farba = farba;
        this.pohlaSa = pohlaSa;
    }

    public TypFigurky getTyp() {
        return typ;
    }

    public Farba getFarba() {
        return farba;
    }

    public boolean jePohlaSa() {
        return pohlaSa;
    }

    public void setPohlaSa(boolean pohlaSa) {
        this.pohlaSa = pohlaSa;
    }

    public String getSymbol() {
        return typ.getSymbol(farba);
    }
}