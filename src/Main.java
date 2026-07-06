import java.sql.*;
import java.util.Scanner;

public class Main {

    static final String HOST = "localhost";
    static final String PORT = "5432";
    static final String DB_NAME = "library_db";
    static final String USER = "postgres";
    static final String PASSWORD = "1234"; 

    static Scanner sc = new Scanner(System.in);

    public static void main(String[] args) {
        createDatabaseIfNotExists();
        createTables();

        boolean running = true;
        while (running) {
            System.out.println("\n===== LIBRARY MANAGEMENT SYSTEM =====");
            System.out.println("1. Add Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Register Member");
            System.out.println("6. View All Members");
            System.out.println("7. Issue Book");
            System.out.println("8. Return Book");
            System.out.println("9. Exit");
            System.out.print("Enter your choice: ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
                continue;
            }

            switch (choice) {
                case 1: addBook(); break;
                case 2: viewBooks(); break;
                case 3: updateBook(); break;
                case 4: deleteBook(); break;
                case 5: registerMember(); break;
                case 6: viewMembers(); break;
                case 7: issueBook(); break;
                case 8: returnBook(); break;
                case 9: running = false; System.out.println("Goodbye!"); break;
                default: System.out.println("Invalid choice, try again.");
            }
        }
        sc.close();
    }

    // Reusable connection to the library_db database
    static Connection getConnection() throws SQLException {
        String url = "jdbc:postgresql://" + HOST + ":" + PORT + "/" + DB_NAME;
        return DriverManager.getConnection(url, USER, PASSWORD);
    }

    // ---------- Setup ----------

    static void createDatabaseIfNotExists() {
        String url = "jdbc:postgresql://" + HOST + ":" + PORT + "/postgres";
        try (Connection conn = DriverManager.getConnection(url, USER, PASSWORD);
             Statement stmt = conn.createStatement()) {

            ResultSet rs = stmt.executeQuery(
                "SELECT 1 FROM pg_database WHERE datname = '" + DB_NAME + "'");
            if (!rs.next()) {
                stmt.executeUpdate("CREATE DATABASE " + DB_NAME);
                System.out.println("Database '" + DB_NAME + "' created.");
            }
        } catch (SQLException e) {
            System.out.println("Error creating database:");
            e.printStackTrace();
        }
    }

    static void createTables() {
        String booksTable =
            "CREATE TABLE IF NOT EXISTS books (" +
            "book_id SERIAL PRIMARY KEY," +
            "title VARCHAR(150) NOT NULL," +
            "author VARCHAR(100)," +
            "isbn VARCHAR(20)," +
            "quantity INT DEFAULT 1," +
            "available_copies INT DEFAULT 1)";

        String membersTable =
            "CREATE TABLE IF NOT EXISTS members (" +
            "member_id SERIAL PRIMARY KEY," +
            "name VARCHAR(100) NOT NULL," +
            "phone VARCHAR(15))";

        String issuedBooksTable =
            "CREATE TABLE IF NOT EXISTS issued_books (" +
            "issue_id SERIAL PRIMARY KEY," +
            "book_id INT REFERENCES books(book_id)," +
            "member_id INT REFERENCES members(member_id)," +
            "issue_date DATE DEFAULT CURRENT_DATE," +
            "return_date DATE)";

        try (Connection conn = getConnection(); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(booksTable);
            stmt.executeUpdate(membersTable);
            stmt.executeUpdate(issuedBooksTable);
        } catch (SQLException e) {
            System.out.println("Error creating tables:");
            e.printStackTrace();
        }
    }

    // ---------- Books ----------

    static void addBook() {
        System.out.print("Title: ");
        String title = sc.nextLine();
        System.out.print("Author: ");
        String author = sc.nextLine();
        System.out.print("ISBN: ");
        String isbn = sc.nextLine();
        System.out.print("Quantity: ");
        int qty = Integer.parseInt(sc.nextLine().trim());

        String sql = "INSERT INTO books (title, author, isbn, quantity, available_copies) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setString(3, isbn);
            ps.setInt(4, qty);
            ps.setInt(5, qty);
            ps.executeUpdate();
            System.out.println("Book added successfully.");
        } catch (SQLException e) {
            System.out.println("Error adding book:");
            e.printStackTrace();
        }
    }

    static void viewBooks() {
        String sql = "SELECT * FROM books ORDER BY book_id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s %-25s %-20s %-15s %-5s %-10s%n",
                "ID", "Title", "Author", "ISBN", "Qty", "Available");
            while (rs.next()) {
                System.out.printf("%-5d %-25s %-20s %-15s %-5d %-10d%n",
                    rs.getInt("book_id"), rs.getString("title"), rs.getString("author"),
                    rs.getString("isbn"), rs.getInt("quantity"), rs.getInt("available_copies"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching books:");
            e.printStackTrace();
        }
    }

    static void updateBook() {
        System.out.print("Enter Book ID to update: ");
        int id = Integer.parseInt(sc.nextLine().trim());
        System.out.print("New Title: ");
        String title = sc.nextLine();
        System.out.print("New Author: ");
        String author = sc.nextLine();
        System.out.print("New Quantity: ");
        int qty = Integer.parseInt(sc.nextLine().trim());

        String sql = "UPDATE books SET title=?, author=?, quantity=? WHERE book_id=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, title);
            ps.setString(2, author);
            ps.setInt(3, qty);
            ps.setInt(4, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book updated." : "No book found with that ID.");
        } catch (SQLException e) {
            System.out.println("Error updating book:");
            e.printStackTrace();
        }
    }

    static void deleteBook() {
        System.out.print("Enter Book ID to delete: ");
        int id = Integer.parseInt(sc.nextLine().trim());

        String sql = "DELETE FROM books WHERE book_id=?";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            int rows = ps.executeUpdate();
            System.out.println(rows > 0 ? "Book deleted." : "No book found with that ID.");
        } catch (SQLException e) {
            System.out.println("Cannot delete this book - it may have issue records linked to it.");
        }
    }

    // ---------- Members ----------

    static void registerMember() {
        System.out.print("Name: ");
        String name = sc.nextLine();
        System.out.print("Phone: ");
        String phone = sc.nextLine();

        String sql = "INSERT INTO members (name, phone) VALUES (?, ?)";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.executeUpdate();
            System.out.println("Member registered successfully.");
        } catch (SQLException e) {
            System.out.println("Error registering member:");
            e.printStackTrace();
        }
    }

    static void viewMembers() {
        String sql = "SELECT * FROM members ORDER BY member_id";
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            System.out.printf("%-5s %-25s %-15s%n", "ID", "Name", "Phone");
            while (rs.next()) {
                System.out.printf("%-5d %-25s %-15s%n",
                    rs.getInt("member_id"), rs.getString("name"), rs.getString("phone"));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching members:");
            e.printStackTrace();
        }
    }

    // ---------- Issue / Return ----------

    static void issueBook() {
        System.out.print("Enter Book ID: ");
        int bookId = Integer.parseInt(sc.nextLine().trim());
        System.out.print("Enter Member ID: ");
        int memberId = Integer.parseInt(sc.nextLine().trim());

        String checkSql = "SELECT available_copies FROM books WHERE book_id=?";
        String issueSql = "INSERT INTO issued_books (book_id, member_id) VALUES (?, ?)";
        String updateSql = "UPDATE books SET available_copies = available_copies - 1 WHERE book_id=?";

        try (Connection conn = getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement(checkSql)) {
                ps.setInt(1, bookId);
                ResultSet rs = ps.executeQuery();
                if (!rs.next() || rs.getInt("available_copies") <= 0) {
                    System.out.println("Book not available.");
                    return;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(issueSql)) {
                ps.setInt(1, bookId);
                ps.setInt(2, memberId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }
            System.out.println("Book issued successfully.");
        } catch (SQLException e) {
            System.out.println("Error issuing book (check that the Book ID and Member ID both exist):");
            e.printStackTrace();
        }
    }

    static void returnBook() {
        String listSql =
            "SELECT ib.issue_id, b.title, m.name, ib.issue_date " +
            "FROM issued_books ib " +
            "JOIN books b ON ib.book_id = b.book_id " +
            "JOIN members m ON ib.member_id = m.member_id " +
            "WHERE ib.return_date IS NULL " +
            "ORDER BY ib.issue_id";

        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(listSql)) {

            System.out.println("Currently issued books:");
            System.out.printf("%-5s %-25s %-20s %-12s%n", "ID", "Book Title", "Member", "Issue Date");
            boolean any = false;
            while (rs.next()) {
                any = true;
                System.out.printf("%-5d %-25s %-20s %-12s%n",
                    rs.getInt("issue_id"), rs.getString("title"), rs.getString("name"),
                    rs.getDate("issue_date").toString());
            }
            if (!any) {
                System.out.println("No books are currently issued.");
                return;
            }
        } catch (SQLException e) {
            System.out.println("Error fetching issued books:");
            e.printStackTrace();
            return;
        }

        System.out.print("Enter Issue ID to return: ");
        int issueId = Integer.parseInt(sc.nextLine().trim());

        String findSql = "SELECT book_id FROM issued_books WHERE issue_id=? AND return_date IS NULL";
        String returnSql = "UPDATE issued_books SET return_date = CURRENT_DATE WHERE issue_id=?";
        String updateSql = "UPDATE books SET available_copies = available_copies + 1 WHERE book_id=?";

        try (Connection conn = getConnection()) {
            int bookId = -1;
            try (PreparedStatement ps = conn.prepareStatement(findSql)) {
                ps.setInt(1, issueId);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) {
                    bookId = rs.getInt("book_id");
                } else {
                    System.out.println("No active issue record found with that ID.");
                    return;
                }
            }
            try (PreparedStatement ps = conn.prepareStatement(returnSql)) {
                ps.setInt(1, issueId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, bookId);
                ps.executeUpdate();
            }
            System.out.println("Book returned successfully.");
        } catch (SQLException e) {
            System.out.println("Error returning book:");
            e.printStackTrace();
        }
    }
}