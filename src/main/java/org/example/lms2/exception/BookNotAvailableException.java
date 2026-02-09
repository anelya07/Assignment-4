package org.example.lms2.exception;

public class BookNotAvailableException extends RuntimeException {
    public BookNotAvailableException(String title) {
        super("Book '" + title + "' is not available");
    }
}


