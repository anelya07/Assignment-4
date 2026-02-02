package org.example.lms2.controller;

import org.example.lms2.entity.Book;
import org.example.lms2.service.AddBook;
import org.example.lms2.service.RemoveBook;
import org.example.lms2.service.ShowBook;
import org.example.lms2.service.Reserve;
import org.example.lms2.entity.Library;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/")
public class BookController {

    private final Library library = new Library("Central Library", "Astana");

    @GetMapping
    public List<Book> getAllBooks() {
        ShowBook service = new ShowBook();
        service.show(library);
        return library.getBooks();
    }

    @PostMapping
    public String addBook(@RequestBody Book book) {
        AddBook service = new AddBook();
        service.add(library, book);
        return "Book added";
    }

    @DeleteMapping("/{title}")
    public String deleteBook(@PathVariable String title) {
        library.getBooks().clear();
        ShowBook show = new ShowBook();
        show.show(library);

        Book book = library.getBooks().stream()
                .filter(b -> b.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);

        if (book == null) {
            return "Book not found";
        }

        RemoveBook service = new RemoveBook();
        service.remove(library, book);
        return "Book removed";
    }

    @PutMapping("/reserve/{title}")
    public String reserveBook(@PathVariable String title) {
        library.getBooks().clear();
        ShowBook show = new ShowBook();
        show.show(library);

        Book book = library.getBooks().stream()
                .filter(b -> b.getTitle().equalsIgnoreCase(title))
                .findFirst()
                .orElse(null);

        if (book == null) {
            return "Book not found";
        }

        Reserve service = new Reserve();
        service.reserve(book);
        return "Book reserved";
    }
}
