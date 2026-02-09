package org.example.lms2.service;

import org.example.lms2.entity.Book;
import org.example.lms2.entity.Library;
import org.example.lms2.exception.BookNotFoundException;


public class FindBook implements BookService {
    public Book findByTitle(Library library, String title) {
        for (Book b : library.getBooks()) {
            if (b.getTitle().equalsIgnoreCase(title)) {
                return b;
            }
        }
        throw new BookNotFoundException(title);

    }

    @Override
    public void process(boolean status) {
        if (!status) {
            System.out.println("Book not found.");
        }
    }
}

