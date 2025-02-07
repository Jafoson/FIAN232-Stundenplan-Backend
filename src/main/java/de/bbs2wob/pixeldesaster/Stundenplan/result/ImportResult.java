package de.bbs2wob.pixeldesaster.Stundenplan.result;

import de.bbs2wob.pixeldesaster.Stundenplan.error.ImportError;

import java.util.ArrayList;
import java.util.List;

public class ImportResult {
    private int successCount = 0;
    private int failureCount = 0;
    private final List<ImportError> errors = new ArrayList<>();

    public void incrementSuccessCount() {
        successCount++;
    }

    public void incrementFailureCount() {
        failureCount++;
    }

    public void addError(ImportError error) {
        errors.add(error);
    }

    public int getSuccessCount() {
        return successCount;
    }

    public int getFailureCount() {
        return failureCount;
    }

    public List<ImportError> getErrors() {
        return errors;
    }
}