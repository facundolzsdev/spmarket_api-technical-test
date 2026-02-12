package com.fdev.spmarket.exception;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String entityName, Long id) {
        super(String.format("%s with ID: %d not found", entityName, id));
    }
}