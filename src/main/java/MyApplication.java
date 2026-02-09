import java.util.InputMismatchException;
import java.util.Scanner;
import java.sql.Connection;
import java.sql.PreparedStatement;

import org.example.lms2.data.DBConnection;
import org.example.lms2.entity.*;
import org.example.lms2.service.*;

public class MyApplication {

    private final Scanner scanner = new Scanner(System.in);
    private final Library library;
    private final LibraryMember member;

    public MyApplication(Library library, LibraryMember member) {
        this.library = library;
        this.member = member;

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "INSERT INTO libraries(name, address) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, library.getLibraryName());
            ps.setString(2, library.getAddress());
            ps.executeUpdate();
        }
        catch (Exception e) {
            System.out.println("Library DB error: " + e.getMessage());
        }

    }

    private void mainMenu() {
        System.out.println();
        System.out.println("--- Library Management System ---");
        System.out.println("1. Show all books");
        System.out.println("2. Add book");
        System.out.println("3. Remove book");
        System.out.println("4. Find book by title");
        System.out.println("5. Filter books by genre");
        System.out.println("6. Reserve book");
        System.out.println("7. Exit");
        System.out.print("Choose option: ");
    }

    public void start() {
        while (true) {
            mainMenu();
            try {
                int option = scanner.nextInt();
                scanner.nextLine();

                switch (option) {
                    case 1: showAllBooks(); break;
                    case 2: addBookMenu(); break;
                    case 3: removeBookMenu(); break;
                    case 4: findBookMenu(); break;
                    case 5: filterMenu(); break;
                    case 6: reserveMenu(); break;
                    default: return;
                }
            } catch (InputMismatchException e) {
                System.out.println("Input must be a number.");
                scanner.nextLine();
            }

            System.out.println("______________________________");

        }
    }

    private void showAllBooks() {
        ShowBook service = new ShowBook();
        service.show(library);
    }

    private void addBookMenu() {
        System.out.print("Title: ");
        String title = scanner.nextLine();
        System.out.print("Author: ");
        String author = scanner.nextLine();
        System.out.print("Genre: ");
        String genre = scanner.nextLine();
        System.out.print("Barcode: ");
        int barcode = scanner.nextInt();

        try {
            Book book = new Book(title, author, genre, barcode);
            AddBook service = new AddBook();
            service.add(library, book);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }

    private void removeBookMenu() {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();

        FindBook find = new FindBook();
        try {
            Book book = find.findByTitle(library, title);
            RemoveBook service = new RemoveBook();
            service.remove(library, book);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }

    }

    private void findBookMenu() {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();

        FindBook find = new FindBook();
        try {
            Book book = find.findByTitle(library, title);
            System.out.println(book);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }


    private void filterMenu() {
        System.out.print("Enter genre: ");
        String genre = scanner.nextLine();

        FilterBook service = new FilterBook();
        service.filterByGenre(library, genre);
    }

    private void reserveMenu() {
        System.out.print("Enter title: ");
        String title = scanner.nextLine();

        FindBook find = new FindBook();
        try {
            Book book = find.findByTitle(library, title);
            Reserve service = new Reserve();
            service.reserve(book);
        } catch (RuntimeException e) {
            System.out.println(e.getMessage());
        }
    }
}



