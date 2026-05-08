package com.stmarys.library.app;

import com.stmarys.library.dao.BookDAO;
import com.stmarys.library.dao.MemberDAO;
import com.stmarys.library.dao.BorrowRecordDAO;
import com.stmarys.library.model.Book;
import com.stmarys.library.model.Member;
import com.stmarys.library.model.BorrowRecord;

import java.util.List;
import java.util.Scanner;

public class LibraryApp {

    private static final Scanner scanner = new Scanner(System.in);
    private static final BookDAO bookDAO = new BookDAO();
    private static final MemberDAO memberDAO = new MemberDAO();
    private static final BorrowRecordDAO borrowDAO = new BorrowRecordDAO();

    public static void main(String[] args) {
        System.out.println("==============================================");
        System.out.println("  St Mary's Digital Library Management System");
        System.out.println("==============================================");

        boolean running = true;
        while (running) {
            showMainMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1 -> manageBooks();
                case 2 -> manageMembers();
                case 3 -> manageBorrowing();
                case 4 -> searchRecords();
                case 5 -> {
                    System.out.println("\nThank you for using the Library System. Goodbye!");
                    running = false;
                }
                default -> System.out.println("\nInvalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    // ======================== MAIN MENU ========================
    private static void showMainMenu() {
        System.out.println("\n---------- MAIN MENU ----------");
        System.out.println("1. Manage Books");
        System.out.println("2. Manage Members");
        System.out.println("3. Manage Borrowing Records");
        System.out.println("4. Search Records");
        System.out.println("5. Exit System");
        System.out.println("-------------------------------");
    }

    // ======================== BOOK MANAGEMENT ========================
    private static void manageBooks() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Book Management ---");
            System.out.println("1. Add New Book");
            System.out.println("2. View All Books");
            System.out.println("3. Update Book");
            System.out.println("4. Delete Book");
            System.out.println("5. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1 -> addBook();
                case 2 -> viewAllBooks();
                case 3 -> updateBook();
                case 4 -> deleteBook();
                case 5 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addBook() {
        System.out.println("\n--- Add New Book ---");
        int id = getIntInput("Enter Book ID: ");

        // Check if book already exists
        if (bookDAO.getBookById(id) != null) {
            System.out.println("Error: A book with ID " + id + " already exists.");
            return;
        }

        String title = getStringInput("Enter Title: ");
        String author = getStringInput("Enter Author: ");
        String category = getStringInput("Enter Category: ");
        String status = getStringInput("Enter Availability Status (Available/Borrowed): ");

        Book book = new Book(id, title, author, category, status);
        if (bookDAO.addBook(book)) {
            System.out.println("Book added successfully!");
        } else {
            System.out.println("Failed to add book.");
        }
    }

    private static void viewAllBooks() {
        List<Book> books = bookDAO.getAllBooks();
        if (books.isEmpty()) {
            System.out.println("\nNo books found in the library.");
            return;
        }
        System.out.println("\n--- All Books ---");
        printBookHeader();
        for (Book book : books) {
            System.out.println(book);
        }
        printBookFooter();
        System.out.println("Total books: " + books.size());
    }

    private static void updateBook() {
        System.out.println("\n--- Update Book ---");
        int id = getIntInput("Enter Book ID to update: ");
        Book existing = bookDAO.getBookById(id);

        if (existing == null) {
            System.out.println("Book not found with ID: " + id);
            return;
        }

        System.out.println("Current details: " + existing);
        System.out.println("(Press Enter to keep current value)");

        String title = getStringInputOptional("New Title [" + existing.getTitle() + "]: ");
        String author = getStringInputOptional("New Author [" + existing.getAuthor() + "]: ");
        String category = getStringInputOptional("New Category [" + existing.getCategory() + "]: ");
        String status = getStringInputOptional("New Status [" + existing.getAvailabilityStatus() + "]: ");

        existing.setTitle(title.isEmpty() ? existing.getTitle() : title);
        existing.setAuthor(author.isEmpty() ? existing.getAuthor() : author);
        existing.setCategory(category.isEmpty() ? existing.getCategory() : category);
        existing.setAvailabilityStatus(status.isEmpty() ? existing.getAvailabilityStatus() : status);

        if (bookDAO.updateBook(existing)) {
            System.out.println("Book updated successfully!");
        } else {
            System.out.println("Failed to update book.");
        }
    }

    private static void deleteBook() {
        System.out.println("\n--- Delete Book ---");
        int id = getIntInput("Enter Book ID to delete: ");
        Book existing = bookDAO.getBookById(id);

        if (existing == null) {
            System.out.println("Book not found with ID: " + id);
            return;
        }

        System.out.println("Book to delete: " + existing);
        String confirm = getStringInput("Are you sure you want to delete this book? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            if (bookDAO.deleteBook(id)) {
                System.out.println("Book deleted successfully!");
            } else {
                System.out.println("Failed to delete book.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ======================== MEMBER MANAGEMENT ========================
    private static void manageMembers() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Member Management ---");
            System.out.println("1. Add New Member");
            System.out.println("2. View All Members");
            System.out.println("3. Update Member");
            System.out.println("4. Delete Member");
            System.out.println("5. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1 -> addMember();
                case 2 -> viewAllMembers();
                case 3 -> updateMember();
                case 4 -> deleteMember();
                case 5 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addMember() {
        System.out.println("\n--- Add New Member ---");
        int id = getIntInput("Enter Member ID: ");

        if (memberDAO.getMemberById(id) != null) {
            System.out.println("Error: A member with ID " + id + " already exists.");
            return;
        }

        String name = getStringInput("Enter Name: ");
        String email = getStringInput("Enter Email: ");

        // Basic email validation
        if (!email.contains("@") || !email.contains(".")) {
            System.out.println("Warning: Email format appears invalid. Proceeding anyway.");
        }

        String type = getStringInput("Enter Membership Type (Student/Staff): ");

        Member member = new Member(id, name, email, type);
        if (memberDAO.addMember(member)) {
            System.out.println("Member registered successfully!");
        } else {
            System.out.println("Failed to add member.");
        }
    }

    private static void viewAllMembers() {
        List<Member> members = memberDAO.getAllMembers();
        if (members.isEmpty()) {
            System.out.println("\nNo members found.");
            return;
        }
        System.out.println("\n--- All Members ---");
        printMemberHeader();
        for (Member member : members) {
            System.out.println(member);
        }
        printMemberFooter();
        System.out.println("Total members: " + members.size());
    }

    private static void updateMember() {
        System.out.println("\n--- Update Member ---");
        int id = getIntInput("Enter Member ID to update: ");
        Member existing = memberDAO.getMemberById(id);

        if (existing == null) {
            System.out.println("Member not found with ID: " + id);
            return;
        }

        System.out.println("Current details: " + existing);
        System.out.println("(Press Enter to keep current value)");

        String name = getStringInputOptional("New Name [" + existing.getMemberName() + "]: ");
        String email = getStringInputOptional("New Email [" + existing.getEmail() + "]: ");
        String type = getStringInputOptional("New Type [" + existing.getMembershipType() + "]: ");

        existing.setMemberName(name.isEmpty() ? existing.getMemberName() : name);
        existing.setEmail(email.isEmpty() ? existing.getEmail() : email);
        existing.setMembershipType(type.isEmpty() ? existing.getMembershipType() : type);

        if (memberDAO.updateMember(existing)) {
            System.out.println("Member updated successfully!");
        } else {
            System.out.println("Failed to update member.");
        }
    }

    private static void deleteMember() {
        System.out.println("\n--- Delete Member ---");
        int id = getIntInput("Enter Member ID to delete: ");
        Member existing = memberDAO.getMemberById(id);

        if (existing == null) {
            System.out.println("Member not found with ID: " + id);
            return;
        }

        System.out.println("Member to delete: " + existing);
        String confirm = getStringInput("Are you sure you want to delete this member? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            if (memberDAO.deleteMember(id)) {
                System.out.println("Member deleted successfully!");
            } else {
                System.out.println("Failed to delete member.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    // ======================== BORROWING MANAGEMENT ========================
    private static void manageBorrowing() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Borrowing Management ---");
            System.out.println("1. Add New Borrow Record");
            System.out.println("2. View All Borrow Records");
            System.out.println("3. Update Return Status");
            System.out.println("4. Delete Borrow Record");
            System.out.println("5. View Overdue Books");
            System.out.println("6. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1 -> addBorrowRecord();
                case 2 -> viewAllBorrowRecords();
                case 3 -> updateReturnStatus();
                case 4 -> deleteBorrowRecord();
                case 5 -> viewOverdueBooks();
                case 6 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    private static void addBorrowRecord() {
        System.out.println("\n--- Add New Borrow Record ---");
        int recordId = getIntInput("Enter Record ID: ");

        if (borrowDAO.getRecordById(recordId) != null) {
            System.out.println("Error: A record with ID " + recordId + " already exists.");
            return;
        }

        int bookId = getIntInput("Enter Book ID: ");
        // Verify book exists
        if (bookDAO.getBookById(bookId) == null) {
            System.out.println("Error: No book found with ID " + bookId);
            return;
        }

        int memberId = getIntInput("Enter Member ID: ");
        // Verify member exists
        if (memberDAO.getMemberById(memberId) == null) {
            System.out.println("Error: No member found with ID " + memberId);
            return;
        }

        String borrowDate = getStringInput("Enter Borrow Date (YYYY-MM-DD): ");
        String dueDate = getStringInput("Enter Due Date (YYYY-MM-DD): ");
        String status = getStringInput("Enter Return Status (Borrowed/Returned/Overdue): ");

        BorrowRecord record = new BorrowRecord(recordId, bookId, memberId, borrowDate, dueDate, status);
        if (borrowDAO.addBorrowRecord(record)) {
            // Update book availability
            Book book = bookDAO.getBookById(bookId);
            book.setAvailabilityStatus("Borrowed");
            bookDAO.updateBook(book);
            System.out.println("Borrow record added successfully!");
        } else {
            System.out.println("Failed to add borrow record.");
        }
    }

    private static void viewAllBorrowRecords() {
        List<BorrowRecord> records = borrowDAO.getAllBorrowRecords();
        if (records.isEmpty()) {
            System.out.println("\nNo borrow records found.");
            return;
        }
        System.out.println("\n--- All Borrow Records ---");
        printBorrowHeader();
        for (BorrowRecord record : records) {
            System.out.println(record);
        }
        printBorrowFooter();
        System.out.println("Total records: " + records.size());
    }

    private static void updateReturnStatus() {
        System.out.println("\n--- Update Return Status ---");
        int recordId = getIntInput("Enter Record ID: ");
        BorrowRecord existing = borrowDAO.getRecordById(recordId);

        if (existing == null) {
            System.out.println("Record not found with ID: " + recordId);
            return;
        }

        System.out.println("Current record: " + existing);
        String newStatus = getStringInput("Enter new status (Borrowed/Returned/Overdue): ");

        if (borrowDAO.updateReturnStatus(recordId, newStatus)) {
            // If returned, update book availability
            if (newStatus.equalsIgnoreCase("Returned")) {
                Book book = bookDAO.getBookById(existing.getBookId());
                if (book != null) {
                    book.setAvailabilityStatus("Available");
                    bookDAO.updateBook(book);
                }
            }
            System.out.println("Borrow record updated successfully!");
        } else {
            System.out.println("Failed to update record.");
        }
    }

    private static void deleteBorrowRecord() {
        System.out.println("\n--- Delete Borrow Record ---");
        int recordId = getIntInput("Enter Record ID to delete: ");
        BorrowRecord existing = borrowDAO.getRecordById(recordId);

        if (existing == null) {
            System.out.println("Record not found with ID: " + recordId);
            return;
        }

        System.out.println("Record to delete: " + existing);
        String confirm = getStringInput("Are you sure you want to delete this record? (yes/no): ");
        if (confirm.equalsIgnoreCase("yes")) {
            if (borrowDAO.deleteBorrowRecord(recordId)) {
                System.out.println("Borrow record deleted successfully!");
            } else {
                System.out.println("Failed to delete record.");
            }
        } else {
            System.out.println("Delete cancelled.");
        }
    }

    private static void viewOverdueBooks() {
        List<BorrowRecord> overdue = borrowDAO.getOverdueRecords();
        if (overdue.isEmpty()) {
            System.out.println("\nNo overdue books found.");
            return;
        }
        System.out.println("\n--- Overdue Books ---");
        printBorrowHeader();
        for (BorrowRecord record : overdue) {
            System.out.println(record);
        }
        printBorrowFooter();
        System.out.println("Total overdue: " + overdue.size());
    }

    // ======================== SEARCH RECORDS ========================
    private static void searchRecords() {
        boolean back = false;
        while (!back) {
            System.out.println("\n--- Search Records ---");
            System.out.println("1. Search Books by Title");
            System.out.println("2. Search Books by Author");
            System.out.println("3. Search Books by ID");
            System.out.println("4. Search Members by Name");
            System.out.println("5. Search Members by ID");
            System.out.println("6. Search Borrow Records by Member ID");
            System.out.println("7. Search Borrow Records by Book ID");
            System.out.println("8. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");
            switch (choice) {
                case 1 -> {
                    String title = getStringInput("Enter title to search: ");
                    List<Book> books = bookDAO.searchByTitle(title);
                    if (books.isEmpty()) {
                        System.out.println("No books found matching: " + title);
                    } else {
                        printBookHeader();
                        books.forEach(System.out::println);
                        printBookFooter();
                    }
                }
                case 2 -> {
                    String author = getStringInput("Enter author to search: ");
                    List<Book> books = bookDAO.searchByAuthor(author);
                    if (books.isEmpty()) {
                        System.out.println("No books found by author: " + author);
                    } else {
                        printBookHeader();
                        books.forEach(System.out::println);
                        printBookFooter();
                    }
                }
                case 3 -> {
                    int id = getIntInput("Enter Book ID: ");
                    Book book = bookDAO.getBookById(id);
                    if (book == null) {
                        System.out.println("No book found with ID: " + id);
                    } else {
                        printBookHeader();
                        System.out.println(book);
                        printBookFooter();
                    }
                }
                case 4 -> {
                    String name = getStringInput("Enter member name to search: ");
                    List<Member> members = memberDAO.searchByName(name);
                    if (members.isEmpty()) {
                        System.out.println("No members found matching: " + name);
                    } else {
                        printMemberHeader();
                        members.forEach(System.out::println);
                        printMemberFooter();
                    }
                }
                case 5 -> {
                    int id = getIntInput("Enter Member ID: ");
                    Member member = memberDAO.getMemberById(id);
                    if (member == null) {
                        System.out.println("No member found with ID: " + id);
                    } else {
                        printMemberHeader();
                        System.out.println(member);
                        printMemberFooter();
                    }
                }
                case 6 -> {
                    int memberId = getIntInput("Enter Member ID: ");
                    List<BorrowRecord> records = borrowDAO.searchByMemberId(memberId);
                    if (records.isEmpty()) {
                        System.out.println("No records found for member ID: " + memberId);
                    } else {
                        printBorrowHeader();
                        records.forEach(System.out::println);
                        printBorrowFooter();
                    }
                }
                case 7 -> {
                    int bookId = getIntInput("Enter Book ID: ");
                    List<BorrowRecord> records = borrowDAO.searchByBookId(bookId);
                    if (records.isEmpty()) {
                        System.out.println("No records found for book ID: " + bookId);
                    } else {
                        printBorrowHeader();
                        records.forEach(System.out::println);
                        printBorrowFooter();
                    }
                }
                case 8 -> back = true;
                default -> System.out.println("Invalid choice.");
            }
        }
    }

    // ======================== TABLE FORMATTING ========================
    private static void printBookHeader() {
        System.out.println("+" + "-".repeat(10) + "+" + "-".repeat(37) + "+" + "-".repeat(22) + "+" + "-".repeat(20) + "+" + "-".repeat(12) + "+");
        System.out.printf("| %-8s | %-35s | %-20s | %-18s | %-10s |%n", "Book ID", "Title", "Author", "Category", "Status");
        System.out.println("+" + "-".repeat(10) + "+" + "-".repeat(37) + "+" + "-".repeat(22) + "+" + "-".repeat(20) + "+" + "-".repeat(12) + "+");
    }

    private static void printBookFooter() {
        System.out.println("+" + "-".repeat(10) + "+" + "-".repeat(37) + "+" + "-".repeat(22) + "+" + "-".repeat(20) + "+" + "-".repeat(12) + "+");
    }

    private static void printMemberHeader() {
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(22) + "+" + "-".repeat(32) + "+" + "-".repeat(14) + "+");
        System.out.printf("| %-10s | %-20s | %-30s | %-12s |%n", "Member ID", "Name", "Email", "Type");
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(22) + "+" + "-".repeat(32) + "+" + "-".repeat(14) + "+");
    }

    private static void printMemberFooter() {
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(22) + "+" + "-".repeat(32) + "+" + "-".repeat(14) + "+");
    }

    private static void printBorrowHeader() {
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(10) + "+" + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(12) + "+");
        System.out.printf("| %-10s | %-8s | %-10s | %-12s | %-12s | %-10s |%n", "Record ID", "Book ID", "Member ID", "Borrow Date", "Due Date", "Status");
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(10) + "+" + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(12) + "+");
    }

    private static void printBorrowFooter() {
        System.out.println("+" + "-".repeat(12) + "+" + "-".repeat(10) + "+" + "-".repeat(12) + "+" + "-".repeat(14) + "+" + "-".repeat(14) + "+" + "-".repeat(12) + "+");
    }

    // ======================== INPUT HELPERS ========================
    private static int getIntInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                String input = scanner.nextLine().trim();
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Error: Please enter a valid number.");
            }
        }
    }

    private static String getStringInput(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Error: Input cannot be empty.");
        }
    }

    private static String getStringInputOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }
}
