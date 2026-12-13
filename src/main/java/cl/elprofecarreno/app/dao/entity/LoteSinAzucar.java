package cl.elprofecarreno.app.dao.entity;

public class LoteSinAzucar extends Lote {
    public static final String TIPO = "Sin azucar";
    private Edulcorante edulcorante;
    private int nivelDulzor;

    public LoteSinAzucar(String codigo, String nombreProducto, int pesoNetoGramos,
                         int porcentajeCacao, double precioBase, Cliente cliente,
                         Edulcorante edulcorante, int nivelDulzor) {
        super(codigo, nombreProducto, pesoNetoGramos, porcentajeCacao, precioBase, cliente);
        setEdulcorante(edulcorante);
        setNivelDulzor(nivelDulzor);
    }

    public Edulcorante getEdulcorante() { return edulcorante; }
    public void setEdulcorante(Edulcorante e) {
        if (e == null) throw new IllegalArgumentException("Seleccione el edulcorante.");
        this.edulcorante = e;
    }

    public int getNivelDulzor() { return nivelDulzor; }
    public void setNivelDulzor(int n) {
        if (n < 1 || n > 5) throw new IllegalArgumentException("El nivel de dulzor debe estar entre 1 y 5.");
        this.nivelDulzor = n;
    }

    @Override public String getTipo() { return TIPO; }

    @Override public double calcularCostoProduccion() {
        return getPrecioBase() + getPesoNetoGramos() * 30.0 + nivelDulzor * 200.0;
    }

    @Override public String generarEtiqueta() {
        return "Lote " + getCodigo() + " | " + getNombreProducto()
             + " | " + edulcorante.getValor() + " (dulzor " + nivelDulzor + ")";
    }
}