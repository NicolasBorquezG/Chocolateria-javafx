package cl.elprofecarreno.app.dao.entity;

public abstract class Lote implements Etiquetable {
    private int id;
    private String codigo;
    private String nombreProducto;
    private int pesoNetoGramos;
    private int porcentajeCacao;
    private double precioBase;
    private EstadoLote estado;
    private Cliente cliente;

    protected Lote(String codigo, String nombreProducto, int pesoNetoGramos,
                   int porcentajeCacao, double precioBase, Cliente cliente) {
        setCodigo(codigo);
        setNombreProducto(nombreProducto);
        setPesoNetoGramos(pesoNetoGramos);
        setPorcentajeCacao(porcentajeCacao);
        setPrecioBase(precioBase);
        setCliente(cliente);
        this.estado = EstadoLote.EN_PREPARACION; // C6: arranca en el primero
    }

    public int getId() { return id; }
    public void setId(int id) { if (id < 0) throw new IllegalArgumentException("ID negativo."); this.id = id; }

    public String getCodigo() { return codigo; }
    public void setCodigo(String c) { // C5: formato inmutable
        if (c == null || !c.matches("^CH\\d{4}$"))
            throw new IllegalArgumentException("Codigo invalido. Formato esperado: CH0001");
        this.codigo = c;
    }

    public String getNombreProducto() { return nombreProducto; }
    public void setNombreProducto(String n) {
        if (n == null || n.isBlank()) throw new IllegalArgumentException("El nombre del producto es obligatorio.");
        if (n.length() > 100) throw new IllegalArgumentException("El nombre no puede superar 100 caracteres.");
        this.nombreProducto = n.trim();
    }

    public int getPesoNetoGramos() { return pesoNetoGramos; }
    public void setPesoNetoGramos(int p) {
        if (p < 10 || p > 5000) throw new IllegalArgumentException("El peso debe estar entre 10 y 5000 g.");
        this.pesoNetoGramos = p;
    }

    public int getPorcentajeCacao() { return porcentajeCacao; }
    public void setPorcentajeCacao(int c) {
        if (c < 1 || c > 100) throw new IllegalArgumentException("El % de cacao debe estar entre 1 y 100.");
        this.porcentajeCacao = c;
    }

    public double getPrecioBase() { return precioBase; }
    public void setPrecioBase(double p) {
        if (p <= 0) throw new IllegalArgumentException("El precio base debe ser mayor que 0.");
        this.precioBase = p;
    }

    public EstadoLote getEstado() { return estado; }
    public void setEstado(EstadoLote e) {
        if (e == null) throw new IllegalArgumentException("El estado es obligatorio.");
        this.estado = e;
    }

    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente c) {
        if (c == null) throw new IllegalArgumentException("El cliente es obligatorio.");
        this.cliente = c;
    }

    public abstract String getTipo();
    public abstract double calcularCostoProduccion(); // C2

    @Override public String toString() { return codigo + " - " + nombreProducto; }
}