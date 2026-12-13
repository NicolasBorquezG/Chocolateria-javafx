package cl.elprofecarreno.app.dao.entity;

public class Cliente {
    private int id;
    private String rut;
    private String nombreCompleto;
    private String telefono;

    public Cliente(String rut, String nombreCompleto, String telefono) {
        setRut(rut); setNombreCompleto(nombreCompleto); setTelefono(telefono);
    }

    public int getId() { return id; }
    public void setId(int id) { if (id < 0) throw new IllegalArgumentException("ID negativo."); this.id = id; }

    public String getRut() { return rut; }
    public void setRut(String rut) {
        if (rut == null || !rut.matches("^\\d{1,2}\\.\\d{3}\\.\\d{3}-[\\dKk]$"))
            throw new IllegalArgumentException("RUT invalido. Formato esperado: 12.345.678-9");
        this.rut = rut;
    }

    public String getNombreCompleto() { return nombreCompleto; }
    public void setNombreCompleto(String n) {
        if (n == null || n.isBlank()) throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        this.nombreCompleto = n.trim();
    }

    public String getTelefono() { return telefono; }
    public void setTelefono(String t) {
        if (t == null || !t.matches("^\\d{9}$"))
            throw new IllegalArgumentException("Telefono invalido: deben ser 9 digitos.");
        this.telefono = t;
    }
}