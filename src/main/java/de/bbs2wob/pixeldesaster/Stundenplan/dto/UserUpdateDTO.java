package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;

@Data
@Schema(description = "Daten für die Aktualisierung eines Benutzers")
public class UserUpdateDTO {
    @Schema(description = "Vorname des Benutzers")
    private String name;

    @Schema(description = "Nachname des Benutzers")
    private String lastname;

    @Schema(description = "Telefonnummer des Benutzers")
    private String telefonNummer;

    @Schema(description = "Geburtsdatum des Benutzers")
    private Date birthDate;

    @Schema(description = "Adresse des Benutzers")
    private AddressDTO address;
}