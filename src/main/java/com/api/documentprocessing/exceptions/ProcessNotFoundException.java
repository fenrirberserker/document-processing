package com.api.documentprocessing.exceptions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"cause", "stackTrace", "localizedMessage", "suppressed"})
public class ProcessNotFoundException extends Exception {

    public ProcessNotFoundException(String processId) {
        super("Process not found: " + processId);
    }

    public String getType() {
        return getClass().getSimpleName();
    }
}
