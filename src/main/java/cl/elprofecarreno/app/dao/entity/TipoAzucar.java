package cl.elprofecarreno.app.dao.entity;

public enum TipoAzucar {
    REFINADA("refinada"), RUBIA("rubia"), ORGANICA("organica");
    private final String valor;
    TipoAzucar(String v) { this.valor = v; }
    public String getValor() { return valor; }
    @Override public String toString() { return valor; }
    public static TipoAzucar fromValor(String v) {
        for (TipoAzucar t : values()) if (t.valor.equals(v)) return t;
        throw new IllegalArgumentException("Tipo de azucar invalido: " + v);
    }
}