package cl.elprofecarreno.app.controller.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
public class LoteConAzucarDTO extends LoteDTO {
    private int cantidadAzucarGramos;
    private String tipoAzucar;
}