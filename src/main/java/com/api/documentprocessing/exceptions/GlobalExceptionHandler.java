package com.api.documentprocessing.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FolderNotFoundException.class)
    public ResponseEntity<FolderNotFoundException> handleFolderNotFound(FolderNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
    }

    @ExceptionHandler(ProcessNotFoundException.class)
    public ResponseEntity<ProcessNotFoundException> handleProcessNotFound(ProcessNotFoundException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(e);
    }

    @ExceptionHandler(ProcessAlreadyFinishedException.class)
    public ResponseEntity<ProcessAlreadyFinishedException> handleProcessAlreadyFinished(ProcessAlreadyFinishedException e) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(e);
    }
}
