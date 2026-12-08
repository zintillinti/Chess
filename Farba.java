public enum Farba {
    BIELA, CIERNA;

    public Farba opacna() {
        return this == BIELA ? CIERNA : BIELA;
    }
}