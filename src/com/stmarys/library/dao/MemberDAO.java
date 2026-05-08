package com.stmarys.library.dao;

import com.stmarys.library.model.Member;
import com.stmarys.library.util.DatabaseHelper;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MemberDAO {

    // CREATE - Add a new member
    public boolean addMember(Member member) {
        String sql = "INSERT INTO members (member_id, member_name, email, membership_type) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, member.getMemberId());
            pstmt.setString(2, member.getMemberName());
            pstmt.setString(3, member.getEmail());
            pstmt.setString(4, member.getMembershipType());
            pstmt.executeUpdate();
            return true;

        } catch (SQLException e) {
            System.err.println("Error adding member: " + e.getMessage());
            return false;
        }
    }

    // RETRIEVE - Get all members
    public List<Member> getAllMembers() {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members";
        try (Connection conn = DatabaseHelper.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error retrieving members: " + e.getMessage());
        }
        return members;
    }

    // RETRIEVE - Get member by ID
    public Member getMemberById(int memberId) {
        String sql = "SELECT * FROM members WHERE member_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return mapResultSetToMember(rs);
            }

        } catch (SQLException e) {
            System.err.println("Error finding member: " + e.getMessage());
        }
        return null;
    }

    // RETRIEVE - Search members by name
    public List<Member> searchByName(String name) {
        List<Member> members = new ArrayList<>();
        String sql = "SELECT * FROM members WHERE member_name LIKE ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, "%" + name + "%");
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                members.add(mapResultSetToMember(rs));
            }

        } catch (SQLException e) {
            System.err.println("Error searching members: " + e.getMessage());
        }
        return members;
    }

    // UPDATE - Modify member details
    public boolean updateMember(Member member) {
        String sql = "UPDATE members SET member_name = ?, email = ?, membership_type = ? WHERE member_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, member.getMemberName());
            pstmt.setString(2, member.getEmail());
            pstmt.setString(3, member.getMembershipType());
            pstmt.setInt(4, member.getMemberId());
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error updating member: " + e.getMessage());
            return false;
        }
    }

    // DELETE - Remove a member
    public boolean deleteMember(int memberId) {
        String sql = "DELETE FROM members WHERE member_id = ?";
        try (Connection conn = DatabaseHelper.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, memberId);
            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting member: " + e.getMessage());
            return false;
        }
    }

    // Helper method to map ResultSet to Member object
    private Member mapResultSetToMember(ResultSet rs) throws SQLException {
        return new Member(
                rs.getInt("member_id"),
                rs.getString("member_name"),
                rs.getString("email"),
                rs.getString("membership_type")
        );
    }
}
