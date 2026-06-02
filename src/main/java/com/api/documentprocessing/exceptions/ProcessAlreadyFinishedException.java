package com.api.documentprocessing.exceptions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"cause", "stackTrace", "localizedMessage", "suppressed"})
public class ProcessAlreadyFinishedException extends Exception {

    public ProcessAlreadyFinishedException(String processId) {
        super("Process already finished: " + processId);
    }

    public String getType() {
        return getClass().getSimpleName();
    }
}
