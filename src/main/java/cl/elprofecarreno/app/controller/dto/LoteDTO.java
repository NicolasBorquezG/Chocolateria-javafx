package cl.elprofecarreno.app.controller.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
public class LoteDTO {
    private int id;
    private String codigo;
    private String tipo;
    private String nombreProducto;
    private int pesoNetoGramos;
    private int porcentajeCacao;
    private double precioBase;
    private String estado;
    private int clienteId;
    private String clienteRut;
    private String clienteNombre;
    private String clienteTelefono;
    private double costoProduccion;   // ya con descuento aplicado si corresponde
    private boolean descuentoAplicado;
}