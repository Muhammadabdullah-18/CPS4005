package com.stmarys.library.gui;

import com.stmarys.library.dao.BookDAO;
import com.stmarys.library.dao.BorrowRecordDAO;
import com.stmarys.library.dao.MemberDAO;
import com.stmarys.library.model.Book;
import com.stmarys.library.model.BorrowRecord;
import com.stmarys.library.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

public class BorrowPanel extends JPanel {

    private final BorrowRecordDAO borrowDAO = new BorrowRecordDAO();
    private final BookDAO bookDAO = new BookDAO();
    private final MemberDAO memberDAO = new MemberDAO();
    private final DefaultTableModel tableModel;
    private final JTable borrowTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JTextField recordIdField;
    private final JTextField bookIdField;
    private final JTextField memberIdField;
    private final JTextField borrowDateField;
    private final JTextField dueDateField;
    private final JComboBox<String> statusCombo;
    private final JTextField searchField;

    public BorrowPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ========== TOP: Search and Filter Panel ==========
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.setBorder(BorderFactory.createTitledBorder("Search & Filter"));

        searchField = new JTextField(15);
        JComboBox<String> searchBy = new JComboBox<>(new String[]{"Record ID", "Book ID", "Member ID"});
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");
        JButton overdueBtn = new JButton("Show Overdue");
        overdueBtn.setBackground(new Color(255, 193, 7));
        overdueBtn.setForeground(Color.BLACK);

        topPanel.add(new JLabel("Search by: "));
        topPanel.add(searchBy);
        topPanel.add(searchField);
        topPanel.add(searchBtn);
        topPanel.add(clearBtn);
        topPanel.add(Box.createHorizontalStrut(20));
        topPanel.add(overdueBtn);

        add(topPanel, BorderLayout.NORTH);

        // ========== CENTER: Table ==========
        String[] columns = {"Record ID", "Book ID", "Member ID", "Borrow Date", "Due Date", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        borrowTable = new JTable(tableModel);
        borrowTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        borrowTable.setRowHeight(25);
        borrowTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        borrowTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        borrowTable.getTableHeader().setBackground(new Color(0, 102, 153));
        borrowTable.getTableHeader().setForeground(Color.WHITE);

        sorter = new TableRowSorter<>(tableModel);
        borrowTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(borrowTable);
        add(scrollPane, BorderLayout.CENTER);

        // ========== RIGHT: Form Panel ==========
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Borrow Record Details"));
        formPanel.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        recordIdField = new JTextField(15);
        bookIdField = new JTextField(15);
        memberIdField = new JTextField(15);
        borrowDateField = new JTextField(15);
        dueDateField = new JTextField(15);
        statusCombo = new JComboBox<>(new String[]{"Borrowed", "Returned", "Overdue"});

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Record ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(recordIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Book ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(bookIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Member ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(memberIdField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Borrow Date:"), gbc);
        gbc.gridx = 1;
        formPanel.add(borrowDateField, gbc);

        // Date hint
        gbc.gridx = 1; gbc.gridy = 4;
        JLabel dateHint = new JLabel("(YYYY-MM-DD)");
        dateHint.setFont(new Font("SansSerif", Font.ITALIC, 10));
        dateHint.setForeground(Color.GRAY);
        formPanel.add(dateHint, gbc);

        gbc.gridx = 0; gbc.gridy = 5;
        formPanel.add(new JLabel("Due Date:"), gbc);
        gbc.gridx = 1;
        formPanel.add(dueDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 6;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1;
        formPanel.add(statusCombo, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new GridLayout(2, 2, 5, 5));
        JButton addBtn = new JButton("Add");
        JButton updateBtn = new JButton("Update");
        JButton deleteBtn = new JButton("Delete");
        JButton refreshBtn = new JButton("Refresh");

        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);
        updateBtn.setBackground(new Color(0, 123, 255));
        updateBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        refreshBtn.setBackground(new Color(108, 117, 125));
        refreshBtn.setForeground(Color.WHITE);

        buttonPanel.add(addBtn);
        buttonPanel.add(updateBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        gbc.gridx = 0; gbc.gridy = 7; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        formPanel.add(buttonPanel, gbc);

        JButton clearFormBtn = new JButton("Clear Form");
        gbc.gridy = 8;
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(clearFormBtn, gbc);

        add(formPanel, BorderLayout.EAST);

        // ========== Load Data ==========
        loadRecords();

        // ========== Event Listeners ==========

        borrowTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = borrowTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = borrowTable.convertRowIndexToModel(selectedRow);
                    recordIdField.setText(tableModel.getValueAt(modelRow, 0).toString());
                    bookIdField.setText(tableModel.getValueAt(modelRow, 1).toString());
                    memberIdField.setText(tableModel.getValueAt(modelRow, 2).toString());
                    borrowDateField.setText(tableModel.getValueAt(modelRow, 3).toString());
                    dueDateField.setText(tableModel.getValueAt(modelRow, 4).toString());
                    statusCombo.setSelectedItem(tableModel.getValueAt(modelRow, 5).toString());
                    recordIdField.setEditable(false);
                }
            }
        });

        addBtn.addActionListener(e -> addRecord());
        updateBtn.addActionListener(e -> updateRecord());
        deleteBtn.addActionListener(e -> deleteRecord());
        refreshBtn.addActionListener(e -> {
            loadRecords();
            clearForm();
        });
        clearFormBtn.addActionListener(e -> clearForm());

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            String criteria = searchBy.getSelectedItem().toString();
            if (query.isEmpty()) {
                loadRecords();
                return;
            }
            searchRecords(query, criteria);
        });

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadRecords();
        });

        overdueBtn.addActionListener(e -> showOverdue());
    }

    private void loadRecords() {
        tableModel.setRowCount(0);
        List<BorrowRecord> records = borrowDAO.getAllBorrowRecords();
        for (BorrowRecord record : records) {
            tableModel.addRow(new Object[]{
                    record.getRecordId(),
                    record.getBookId(),
                    record.getMemberId(),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.getReturnStatus()
            });
        }
    }

    private void addRecord() {
        // Validate Record ID
        int recordId;
        try {
            recordId = Integer.parseInt(recordIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Record ID must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate Book ID
        int bookId;
        try {
            bookId = Integer.parseInt(bookIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate Member ID
        int memberId;
        try {
            memberId = Integer.parseInt(memberIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Member ID must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if book exists
        Book book = bookDAO.getBookById(bookId);
        if (book == null) {
            JOptionPane.showMessageDialog(this, "No book found with ID: " + bookId, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check if member exists
        Member member = memberDAO.getMemberById(memberId);
        if (member == null) {
            JOptionPane.showMessageDialog(this, "No member found with ID: " + memberId, "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Validate dates
        String borrowDate = borrowDateField.getText().trim();
        String dueDate = dueDateField.getText().trim();

        if (!isValidDate(borrowDate)) {
            JOptionPane.showMessageDialog(this, "Borrow Date must be in YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        if (!isValidDate(dueDate)) {
            JOptionPane.showMessageDialog(this, "Due Date must be in YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check due date is after borrow date
        LocalDate borrow = LocalDate.parse(borrowDate);
        LocalDate due = LocalDate.parse(dueDate);
        if (due.isBefore(borrow)) {
            JOptionPane.showMessageDialog(this, "Due Date must be after Borrow Date.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check duplicate
        if (borrowDAO.getRecordById(recordId) != null) {
            JOptionPane.showMessageDialog(this, "A record with ID " + recordId + " already exists.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String status = statusCombo.getSelectedItem().toString();
        BorrowRecord record = new BorrowRecord(recordId, bookId, memberId, borrowDate, dueDate, status);

        if (borrowDAO.addBorrowRecord(record)) {
            // Update book status
            book.setAvailabilityStatus("Borrowed");
            bookDAO.updateBook(book);
            JOptionPane.showMessageDialog(this, "Borrow record added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadRecords();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add borrow record.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateRecord() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int recordId;
        try {
            recordId = Integer.parseInt(recordIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Record ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int bookId;
        try {
            bookId = Integer.parseInt(bookIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(memberIdField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Member ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String borrowDate = borrowDateField.getText().trim();
        String dueDate = dueDateField.getText().trim();

        if (!isValidDate(borrowDate) || !isValidDate(dueDate)) {
            JOptionPane.showMessageDialog(this, "Dates must be in YYYY-MM-DD format.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to update this record?", "Confirm Update",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String status = statusCombo.getSelectedItem().toString();
        BorrowRecord record = new BorrowRecord(recordId, bookId, memberId, borrowDate, dueDate, status);

        if (borrowDAO.updateBorrowRecord(record)) {
            // If returned, update book availability
            if (status.equalsIgnoreCase("Returned")) {
                Book book = bookDAO.getBookById(bookId);
                if (book != null) {
                    book.setAvailabilityStatus("Available");
                    bookDAO.updateBook(book);
                }
            }
            JOptionPane.showMessageDialog(this, "Borrow record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadRecords();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update record.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteRecord() {
        int selectedRow = borrowTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a record to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = borrowTable.convertRowIndexToModel(selectedRow);
        int recordId = (int) tableModel.getValueAt(modelRow, 0);

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete Record ID: " + recordId + "?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (borrowDAO.deleteBorrowRecord(recordId)) {
            JOptionPane.showMessageDialog(this, "Borrow record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadRecords();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete record.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showOverdue() {
        tableModel.setRowCount(0);
        List<BorrowRecord> overdue = borrowDAO.getOverdueRecords();
        if (overdue.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No overdue books found.", "Overdue Check", JOptionPane.INFORMATION_MESSAGE);
            loadRecords();
            return;
        }
        for (BorrowRecord record : overdue) {
            tableModel.addRow(new Object[]{
                    record.getRecordId(),
                    record.getBookId(),
                    record.getMemberId(),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.getReturnStatus()
            });
        }
        JOptionPane.showMessageDialog(this, overdue.size() + " overdue record(s) found!", "Overdue Check", JOptionPane.WARNING_MESSAGE);
    }

    private void searchRecords(String query, String criteria) {
        tableModel.setRowCount(0);
        List<BorrowRecord> results;

        try {
            int id = Integer.parseInt(query);
            switch (criteria) {
                case "Record ID" -> {
                    BorrowRecord record = borrowDAO.getRecordById(id);
                    results = record != null ? List.of(record) : List.of();
                }
                case "Book ID" -> results = borrowDAO.searchByBookId(id);
                case "Member ID" -> results = borrowDAO.searchByMemberId(id);
                default -> results = borrowDAO.getAllBorrowRecords();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No records found matching: " + query, "Search Result", JOptionPane.INFORMATION_MESSAGE);
            loadRecords();
            return;
        }

        for (BorrowRecord record : results) {
            tableModel.addRow(new Object[]{
                    record.getRecordId(),
                    record.getBookId(),
                    record.getMemberId(),
                    record.getBorrowDate(),
                    record.getDueDate(),
                    record.getReturnStatus()
            });
        }
    }

    private boolean isValidDate(String dateStr) {
        try {
            LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
            return true;
        } catch (DateTimeParseException e) {
            return false;
        }
    }

    private void clearForm() {
        recordIdField.setText("");
        bookIdField.setText("");
        memberIdField.setText("");
        borrowDateField.setText("");
        dueDateField.setText("");
        statusCombo.setSelectedIndex(0);
        recordIdField.setEditable(true);
        borrowTable.clearSelection();
    }
}
