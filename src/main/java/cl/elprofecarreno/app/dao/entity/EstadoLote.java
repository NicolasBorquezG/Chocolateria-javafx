package cl.elprofecarreno.app.dao.entity;

public enum EstadoLote {
    EN_PREPARACION("En preparacion"),
    EN_REPOSO("En reposo"),
    LISTO_PARA_VENTA("Listo para venta"),
    VENDIDO("Vendido");

    private final String etiqueta;
    EstadoLote(String e) { this.etiqueta = e; }
    public String getEtiqueta() { return etiqueta; }

    public EstadoLote siguiente() {
        EstadoLote[] todos = values();
        int i = ordinal() + 1;
        return i < todos.length ? todos[i] : null;
    }
    public boolean esUltimo() { return this == VENDIDO; }

    @Override public String toString() { return etiqueta; }

    public static EstadoLote fromEtiqueta(String s) {
        for (EstadoLote e : values()) if (e.etiqueta.equals(s)) return e;
        throw new IllegalArgumentException("Estado invalido: " + s);
    }
}