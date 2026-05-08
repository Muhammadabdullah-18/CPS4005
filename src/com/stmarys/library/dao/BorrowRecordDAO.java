package com.stmarys.library.dao;

import com.stmarys.library.model.BorrowRecord;
import com.stmarys.library.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BorrowRecordDAO {

    // CREATE - Add a new borrow record
    public boolean addBorrowRecord(BorrowRecord record) {
        String sql = "INSERT INTO borrow_records (record_id, book_id, member_id, borrow_date, due_date, return_status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, record.getRecordId());
            pstmt.setInt(2, record.getBookId());
            pstmt.setInt(3, record.getMemberId());
            pstmt.setString(4, record.getBorrowDate());
            pstmt.setString(5, record.getDueDate());
            pstmt.setString(6, record.getReturnStatus());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding borrow record: " + e.getMessage());
            return false;
        }
    }

    // RETRIEVE - Get all borrow records
    public List<BorrowRecord> getAllBorrowRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving borrow records: " + e.getMessage());
        }
        return records;
    }

    // RETRIEVE - Get record by ID
    public BorrowRecord getRecordById(int recordId) {
        String sql = "SELECT * FROM borrow_records WHERE record_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, recordId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToRecord(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error finding record: " + e.getMessage());
        }
        return null;
    }

    // RETRIEVE - Search records by member ID
    public List<BorrowRecord> searchByMemberId(int memberId) {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records WHERE member_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error searching records: " + e.getMessage());
        }
        return records;
    }

    // RETRIEVE - Search records by book ID
    public List<BorrowRecord> searchByBookId(int bookId) {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records WHERE book_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, bookId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error searching records: " + e.getMessage());
        }
        return records;
    }

    // RETRIEVE - Get overdue books (due date has passed and not returned)
    public List<BorrowRecord> getOverdueRecords() {
        List<BorrowRecord> records = new ArrayList<>();
        String sql = "SELECT * FROM borrow_records WHERE due_date < date('now') AND return_status = 'Borrowed'";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                records.add(mapResultSetToRecord(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error finding overdue records: " + e.getMessage());
        }
        return records;
    }

    // UPDATE - Update borrow record status
    public boolean updateReturnStatus(int recordId, String status) {
        String sql = "UPDATE borrow_records SET return_status = ? WHERE record_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, status);
            pstmt.setInt(2, recordId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating record: " + e.getMessage());
            return false;
        }
    }

    // UPDATE - Update full borrow record
    public boolean updateBorrowRecord(BorrowRecord record) {
        String sql = "UPDATE borrow_records SET book_id = ?, member_id = ?, borrow_date = ?, due_date = ?, return_status = ? WHERE record_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, record.getBookId());
            pstmt.setInt(2, record.getMemberId());
            pstmt.setString(3, record.getBorrowDate());
            pstmt.setString(4, record.getDueDate());
            pstmt.setString(5, record.getReturnStatus());
            pstmt.setInt(6, record.getRecordId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating record: " + e.getMessage());
            return false;
        }
    }

    // DELETE - Remove a borrow record
    public boolean deleteBorrowRecord(int recordId) {
        String sql = "DELETE FROM borrow_records WHERE record_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, recordId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting record: " + e.getMessage());
            return false;
        }
    }

    // Helper method to map ResultSet to BorrowRecord object
    private BorrowRecord mapResultSetToRecord(ResultSet rs) throws SQLException {
        return new BorrowRecord(
                rs.getInt("record_id"),
                rs.getInt("book_id"),
                rs.getInt("member_id"),
                rs.getString("borrow_date"),
                rs.getString("due_date"),
                rs.getString("return_status")
        );
    }
}
