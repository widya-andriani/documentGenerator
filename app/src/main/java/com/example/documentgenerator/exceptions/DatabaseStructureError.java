package com.example.documentgenerator.exceptions;

public class DatabaseStructureError extends Error{
    public DatabaseStructureError(String message) {
        super(message);
    }
}
