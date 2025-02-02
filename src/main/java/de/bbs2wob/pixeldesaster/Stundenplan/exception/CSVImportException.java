package de.bbs2wob.pixeldesaster.Stundenplan.exception;

public class CSVImportException extends RuntimeException {
    public CSVImportException(String message) {
        super(message);
    }

    public CSVImportException(String message, Throwable cause) {
        super(message, cause);
    }
}