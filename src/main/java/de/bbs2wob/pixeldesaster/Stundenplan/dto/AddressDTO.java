package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "Adressdaten")
public class AddressDTO {
    @Schema(description = "Straße")
    private String street;

    @Schema(description = "Hausnummer")
    private String houseNumber;

    @Schema(description = "Postleitzahl")
    private String postalCode;

    @Schema(description = "Stadt")
    private String city;
}