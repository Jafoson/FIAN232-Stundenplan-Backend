package de.bbs2wob.pixeldesaster.Stundenplan.error;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ImportError {
    private int lineNumber;
    private String message;
}