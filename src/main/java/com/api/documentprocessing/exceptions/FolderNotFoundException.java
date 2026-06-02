package com.api.documentprocessing.exceptions;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"cause", "stackTrace", "localizedMessage", "suppressed"})
public class FolderNotFoundException extends Exception {

    public FolderNotFoundException(String folderPath) {
        super("Folder not found: " + folderPath);
    }

    public String getType() {
        return getClass().getSimpleName();
    }
}
