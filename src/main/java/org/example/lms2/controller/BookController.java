package org.example.lms2.controller;

import org.example.lms2.entity.Book;
import org.springframework.web.bind.annotation.*;
import org.example.lms2.data.DBConnection;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")  // Добавьте эту аннотацию
public class BookController {

    @GetMapping
    public List<Book> getAllBooks() {
        System.out.println("GET /api/books called");  // Для отладки
        List<Book> books = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            System.out.println("Database connected successfully");  // Для отладки

            String sql = "SELECT * FROM books";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            int count = 0;
            while (rs.next()) {
                Book book = new Book(
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("genre"),
                        rs.getInt("barcode")
                );
                book.setAvailable(rs.getBoolean("available"));
                books.add(book);
                count++;
            }

            System.out.println("Found " + count + " books in database");  // Для отладки

        } catch (Exception e) {
            System.err.println("Error while showing books: " + e.getMessage());
            e.printStackTrace();  // Полная трассировка ошибки
        }

        return books;
    }

    @PostMapping
    public String addBook(@RequestBody Book book) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO books(title, author, genre, available, barcode) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, book.getTitle());
            ps.setString(2, book.getAuthor());
            ps.setString(3, book.getGenre());
            ps.setBoolean(4, book.getAvailable());
            ps.setInt(5, book.getBarcode());
            ps.executeUpdate();
        } catch (Exception e) {
            System.out.println("Error while adding book." + e.getMessage());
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
                return "Book not found";
            }
        } catch (Exception e) {
            System.out.println("Error while removing " + title + "book." + e.getMessage());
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
                return "Book not found";
            }

            boolean available = rs.getBoolean("available");
            if (!available) {
                return "Book is already reserved";
            }

            String updateSql = "UPDATE books SET available = false WHERE title = ?";
            PreparedStatement updatePs = conn.prepareStatement(updateSql);
            updatePs.setString(1, title);
            updatePs.executeUpdate();

        } catch (Exception e) {
            System.out.println("Error while reserving " + title + "book." + e.getMessage());
        }

        return "Book reserved successfully";
    }

    @PutMapping("/return/{title}")
    public String returnBook(@PathVariable String title) {
        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE books SET available = true WHERE title = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, title);
            int rows = ps.executeUpdate();

            if (rows == 0) {
                return "Book not found";
            }
            return "Book returned successfully";
        } catch (Exception e) {
            return "Error while returning book: " + e.getMessage();
        }
    }
}
