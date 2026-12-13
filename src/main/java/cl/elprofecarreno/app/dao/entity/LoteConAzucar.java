package cl.elprofecarreno.app.dao.entity;

public class LoteConAzucar extends Lote {
    public static final String TIPO = "Con azucar";
    private int cantidadAzucarGramos;
    private TipoAzucar tipoAzucar;

    public LoteConAzucar(String codigo, String nombreProducto, int pesoNetoGramos,
                         int porcentajeCacao, double precioBase, Cliente cliente,
                         int cantidadAzucarGramos, TipoAzucar tipoAzucar) {
        super(codigo, nombreProducto, pesoNetoGramos, porcentajeCacao, precioBase, cliente);
        setCantidadAzucarGramos(cantidadAzucarGramos);
        setTipoAzucar(tipoAzucar);
    }

    public int getCantidadAzucarGramos() { return cantidadAzucarGramos; }
    public void setCantidadAzucarGramos(int c) {
        if (c < 1 || c > 500) throw new IllegalArgumentException("La cantidad de azucar debe estar entre 1 y 500 g.");
        this.cantidadAzucarGramos = c;
    }

    public TipoAzucar getTipoAzucar() { return tipoAzucar; }
    public void setTipoAzucar(TipoAzucar t) {
        if (t == null) throw new IllegalArgumentException("Seleccione el tipo de azucar.");
        this.tipoAzucar = t;
    }

    @Override public String getTipo() { return TIPO; }

    @Override public double calcularCostoProduccion() {
        return getPrecioBase() + getPesoNetoGramos() * 20.0 + cantidadAzucarGramos * 50.0;
    }

    @Override public String generarEtiqueta() {
        return "Lote " + getCodigo() + " | " + getNombreProducto()
             + " | Azucar " + tipoAzucar.getValor() + " " + cantidadAzucarGramos + " g";
    }
}