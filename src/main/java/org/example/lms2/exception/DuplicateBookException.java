package org.example.lms2.exception;

public class DuplicateBookException extends RuntimeException {
    public DuplicateBookException(String title) {
        super("Book with title '" + title + "' already exists");
    }
}
