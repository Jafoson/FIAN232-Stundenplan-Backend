package de.bbs2wob.pixeldesaster.Stundenplan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.Date;
import java.util.Set;

@Data
@Schema(description = "Benutzerdaten")
public class UserDTO {
    @Schema(description = "Eindeutige ID des Benutzers")
    private Long id;

    @Schema(description = "Vorname des Benutzers")
    private String name;

    @Schema(description = "Nachname des Benutzers")
    private String lastname;

    @Schema(description = "E-Mail-Adresse des Benutzers")
    private String email;

    @Schema(description = "Telefonnummer des Benutzers")
    private String telefonNummer;

    @Schema(description = "Geburtsdatum des Benutzers")
    private Date birthDate;

    @Schema(description = "Rollen des Benutzers")
    private Set<String> roles;

    @Schema(description = "IDs der Kurse des Benutzers")
    private Set<Long> courseIds;

    @Schema(description = "Adresse des Benutzers")
    private AddressDTO address;
}