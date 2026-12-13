package cl.elprofecarreno.app.controller.dto;

import lombok.*;
import lombok.experimental.SuperBuilder;

@Getter @Setter @SuperBuilder @NoArgsConstructor @AllArgsConstructor
public class LoteSinAzucarDTO extends LoteDTO {
    private String edulcorante;
    private int nivelDulzor;
}