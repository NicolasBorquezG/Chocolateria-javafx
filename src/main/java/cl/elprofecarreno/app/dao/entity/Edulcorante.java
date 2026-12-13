package cl.elprofecarreno.app.dao.entity;

public enum Edulcorante {
    STEVIA("stevia"), SUCRALOSA("sucralosa"), ERITRITOL("eritritol"), MONK_FRUIT("monk fruit");
    private final String valor;
    Edulcorante(String v) { this.valor = v; }
    public String getValor() { return valor; }
    @Override public String toString() { return valor; }
    public static Edulcorante fromValor(String v) {
        for (Edulcorante e : values()) if (e.valor.equals(v)) return e;
        throw new IllegalArgumentException("Edulcorante invalido: " + v);
    }
}