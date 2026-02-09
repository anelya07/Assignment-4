package org.example.lms2.controller;

import org.example.lms2.entity.Book;
import org.example.lms2.data.DBConnection;
import org.springframework.web.bind.annotation.*;
import org.example.lms2.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/")
public class BookController {

    @GetMapping
    public List<Book> getAllBooks() {
        List<Book> books = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM books";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Book book = new Book(
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        rs.getInt("barcode")
                );
                book.setAvailable(rs.getBoolean("available"));
                books.add(book);
            }
        } catch (Exception e) {
            System.out.println("DB error: " + e.getMessage());
        }

        return books;
    }

    @PostMapping
    public String addBook(@RequestBody Book book) {
        try (Connection conn = DBConnection.getConnection()) {
            // проверка на дубликат
            String checkSql = "SELECT COUNT(*) FROM books WHERE title = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, book.getTitle());
            ResultSet rs = checkPs.executeQuery();
            rs.next();
            if (rs.getInt(1) > 0) {
                throw new DuplicateBookException(book.getTitle());
            }

            String sql = "INSERT INTO books(title, author, genre, available, barcode) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenre());
            ps.setBoolean(4, book.getAvailable());
            ps.setInt(5, book.getBarcode());
            ps.executeUpdate();

        } catch (DuplicateBookException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "DB error: " + e.getMessage());
        }

        return "Book added successfully";
    }

    @DeleteMapping("/{title}")
    public String deleteBook(@PathVariable String title) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "DELETE FROM books WHERE title = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                throw new BookNotFoundException(title);
            }
        } catch (BookNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "DB error: " + e.getMessage());
        }

        return "Book removed successfully";
    }

    @PutMapping("/reserve/{title}")
    public String reserveBook(@PathVariable String title) {
        try (Connection conn = DBConnection.getConnection()) {

            String checkSql = "SELECT available FROM books WHERE title = ?";
            PreparedStatement checkPs = conn.prepareStatement(checkSql);
            checkPs.setString(1, title);
            ResultSet rs = checkPs.executeQuery();

            if (!rs.next()) {
                throw new BookNotFoundException(title);
            }

            boolean available = rs.getBoolean("available");
            if (!available) {
                throw new BookNotAvailableException(title);
            }

            String updateSql = "UPDATE books SET available = false WHERE title = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setString(1, title);
            updatePs.executeUpdate();

        } catch (BookNotFoundException e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, e.getMessage());
        } catch (BookNotAvailableException e) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, e.getMessage());
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "DB error: " + e.getMessage());
        }

        return "Book reserved successfully";
    }
}
