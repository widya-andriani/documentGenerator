package com.example.documentgenerator.exceptions;

public class QueryException extends Exception{

    public QueryException(String message) {
        super(message);
    }

    public QueryException(String message, Throwable rootCause) {
        super(message, rootCause);
    }

    public QueryException(int resId) throws Exception {
        super(String.valueOf(resId));
    }

    public QueryException(int resId, Throwable rootCause) throws Exception {
        super(String.valueOf(resId), rootCause);
    }
}
