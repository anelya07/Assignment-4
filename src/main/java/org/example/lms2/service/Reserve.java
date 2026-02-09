package org.example.lms2.service;

import org.example.lms2.data.DBConnection;
import org.example.lms2.entity.Book;

import java.sql.Connection;
import java.sql.PreparedStatement;
import org.example.lms2.exception.BookNotAvailableException;


public class Reserve implements BookService {
    public void reserve(Book book) {
        if (!book.getAvailable()) {
            throw new BookNotAvailableException(book.getTitle());
        }

        book.setAvailable(false);

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE books SET available = false WHERE title = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, book.getTitle());
            ps.executeUpdate();

            process(true);
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }
    }

    @Override
    public void process(boolean status) {
        if (status)
            System.out.println("Book reserved.");
        else
            System.out.println("Book not available.");
    }
}
