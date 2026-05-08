package com.stmarys.library.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:sqlite:library.db";

        try (Connection conn = DriverManager.getConnection(url)) {
            System.out.println("✓ Connected to SQLite successfully!");

            // Create tables if they don't exist
            Statement stmt = conn.createStatement();
            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS books (
                    book_id INTEGER PRIMARY KEY,
                    title TEXT NOT NULL,
                    author TEXT NOT NULL,
                    category TEXT NOT NULL,
                    availability_status TEXT NOT NULL
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS members (
                    member_id INTEGER PRIMARY KEY,
                    member_name TEXT NOT NULL,
                    email TEXT NOT NULL,
                    membership_type TEXT NOT NULL
                )
            """);

            stmt.executeUpdate("""
                CREATE TABLE IF NOT EXISTS borrow_records (
                    record_id INTEGER PRIMARY KEY,
                    book_id INTEGER NOT NULL,
                    member_id INTEGER NOT NULL,
                    borrow_date DATE NOT NULL,
                    due_date DATE NOT NULL,
                    return_status TEXT NOT NULL
                )
            """);

            System.out.println("✓ Tables created successfully!");

            // Insert sample data (ignore if already exists)
            stmt.executeUpdate("""
                INSERT OR IGNORE INTO books (book_id, title, author, category, availability_status) VALUES
                (1, 'Introduction to Java', 'John Smith', 'Programming', 'Available'),
                (2, 'Database Systems', 'Maria Garcia', 'Computer Science', 'Borrowed'),
                (3, 'Software Engineering Principles', 'Alan Brown', 'Engineering', 'Available')
            """);

            stmt.executeUpdate("""
                INSERT OR IGNORE INTO members (member_id, member_name, email, membership_type) VALUES
                (1, 'Alice Johnson', 'alice.johnson@stmarys.ac.uk', 'Student'),
                (2, 'Michael Lee', 'michael.lee@stmarys.ac.uk', 'Staff'),
                (3, 'Sara Ahmed', 'sara.ahmed@stmarys.ac.uk', 'Student')
            """);

            stmt.executeUpdate("""
                INSERT OR IGNORE INTO borrow_records (record_id, book_id, member_id, borrow_date, due_date, return_status) VALUES
                (1, 2, 1, '2025-03-01', '2025-03-15', 'Borrowed'),
                (2, 1, 2, '2025-03-02', '2025-03-16', 'Returned'),
                (3, 3, 3, '2025-03-05', '2025-03-19', 'Borrowed')
            """);

            System.out.println("✓ Sample data inserted!");

            // Test query
            ResultSet rs = stmt.executeQuery("SELECT * FROM books");
            System.out.println("\n--- Books in Library ---");
            while (rs.next()) {
                System.out.printf("ID: %d | Title: %s | Author: %s | Status: %s%n",
                        rs.getInt("book_id"),
                        rs.getString("title"),
                        rs.getString("author"),
                        rs.getString("availability_status"));
            }

            System.out.println("\n✓ Everything is working! You're ready to start building.");

        } catch (Exception e) {
            System.err.println("✗ Connection failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}