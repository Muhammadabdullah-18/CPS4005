package com.stmarys.library.gui;

import com.stmarys.library.dao.BookDAO;
import com.stmarys.library.model.Book;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class BookPanel extends JPanel {

    private final BookDAO bookDAO = new BookDAO();
    private final DefaultTableModel tableModel;
    private final JTable bookTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JTextField idField;
    private final JTextField titleField;
    private final JTextField authorField;
    private final JTextField categoryField;
    private final JComboBox<String> statusCombo;
    private final JTextField searchField;

    public BookPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ========== TOP: Search Panel ==========
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Books"));

        searchField = new JTextField(20);
        JComboBox<String> searchBy = new JComboBox<>(new String[]{"Title", "Author", "Book ID"});
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");

        searchPanel.add(new JLabel("Search by: "));
        searchPanel.add(searchBy);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        add(searchPanel, BorderLayout.NORTH);

        // ========== CENTER: Table ==========
        String[] columns = {"Book ID", "Title", "Author", "Category", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        bookTable = new JTable(tableModel);
        bookTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        bookTable.setRowHeight(25);
        bookTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        bookTable.getTableHeader().setBackground(new Color(0, 102, 153));
        bookTable.getTableHeader().setForeground(Color.WHITE);

        // Enable sorting
        sorter = new TableRowSorter<>(tableModel);
        bookTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(bookTable);
        add(scrollPane, BorderLayout.CENTER);

        // ========== RIGHT: Form Panel ==========
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Book Details"));
        formPanel.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        idField = new JTextField(15);
        titleField = new JTextField(15);
        authorField = new JTextField(15);
        categoryField = new JTextField(15);
        statusCombo = new JComboBox<>(new String[]{"Available", "Borrowed"});

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Book ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Title:"), gbc);
        gbc.gridx = 1;
        formPanel.add(titleField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Author:"), gbc);
        gbc.gridx = 1;
        formPanel.add(authorField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Category:"), gbc);
        gbc.gridx = 1;
        formPanel.add(categoryField, gbc);

        gbc.gridx = 0; gbc.gridy = 4;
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

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        formPanel.add(buttonPanel, gbc);

        // Clear form button
        JButton clearFormBtn = new JButton("Clear Form");
        gbc.gridy = 6;
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(clearFormBtn, gbc);

        add(formPanel, BorderLayout.EAST);

        // ========== Load Data ==========
        loadBooks();

        // ========== Event Listeners ==========

        // Table row click -> populate form
        bookTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = bookTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = bookTable.convertRowIndexToModel(selectedRow);
                    idField.setText(tableModel.getValueAt(modelRow, 0).toString());
                    titleField.setText(tableModel.getValueAt(modelRow, 1).toString());
                    authorField.setText(tableModel.getValueAt(modelRow, 2).toString());
                    categoryField.setText(tableModel.getValueAt(modelRow, 3).toString());
                    statusCombo.setSelectedItem(tableModel.getValueAt(modelRow, 4).toString());
                    idField.setEditable(false);
                }
            }
        });

        // Add button
        addBtn.addActionListener(e -> addBook());

        // Update button
        updateBtn.addActionListener(e -> updateBook());

        // Delete button
        deleteBtn.addActionListener(e -> deleteBook());

        // Refresh button
        refreshBtn.addActionListener(e -> {
            loadBooks();
            clearForm();
        });

        // Clear form button
        clearFormBtn.addActionListener(e -> clearForm());

        // Search button
        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            String criteria = searchBy.getSelectedItem().toString();
            if (query.isEmpty()) {
                loadBooks();
                return;
            }
            searchBooks(query, criteria);
        });

        // Clear search
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadBooks();
        });
    }

    private void loadBooks() {
        tableModel.setRowCount(0);
        List<Book> books = bookDAO.getAllBooks();
        for (Book book : books) {
            tableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getAvailabilityStatus()
            });
        }
    }

    private void addBook() {
        // Validation
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Book ID is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int bookId;
        try {
            bookId = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Check duplicate
        if (bookDAO.getBookById(bookId) != null) {
            JOptionPane.showMessageDialog(this, "A book with ID " + bookId + " already exists.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String status = statusCombo.getSelectedItem().toString();
        Book book = new Book(bookId, title, author, category, status);

        if (bookDAO.addBook(book)) {
            JOptionPane.showMessageDialog(this, "Book added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add book.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int bookId;
        try {
            bookId = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Book ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String title = titleField.getText().trim();
        String author = authorField.getText().trim();
        String category = categoryField.getText().trim();

        if (title.isEmpty() || author.isEmpty() || category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to update this book?", "Confirm Update",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String status = statusCombo.getSelectedItem().toString();
        Book book = new Book(bookId, title, author, category, status);

        if (bookDAO.updateBook(book)) {
            JOptionPane.showMessageDialog(this, "Book updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update book.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteBook() {
        int selectedRow = bookTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a book to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = bookTable.convertRowIndexToModel(selectedRow);
        int bookId = (int) tableModel.getValueAt(modelRow, 0);
        String title = tableModel.getValueAt(modelRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete:\n\"" + title + "\" (ID: " + bookId + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (bookDAO.deleteBook(bookId)) {
            JOptionPane.showMessageDialog(this, "Book deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete book.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchBooks(String query, String criteria) {
        tableModel.setRowCount(0);
        List<Book> results;

        switch (criteria) {
            case "Title" -> results = bookDAO.searchByTitle(query);
            case "Author" -> results = bookDAO.searchByAuthor(query);
            case "Book ID" -> {
                try {
                    int id = Integer.parseInt(query);
                    Book book = bookDAO.getBookById(id);
                    results = book != null ? List.of(book) : List.of();
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Book ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            default -> results = bookDAO.getAllBooks();
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No books found matching: " + query, "Search Result", JOptionPane.INFORMATION_MESSAGE);
            loadBooks();
            return;
        }

        for (Book book : results) {
            tableModel.addRow(new Object[]{
                    book.getBookId(),
                    book.getTitle(),
                    book.getAuthor(),
                    book.getCategory(),
                    book.getAvailabilityStatus()
            });
        }
    }

    private void clearForm() {
        idField.setText("");
        titleField.setText("");
        authorField.setText("");
        categoryField.setText("");
        statusCombo.setSelectedIndex(0);
        idField.setEditable(true);
        bookTable.clearSelection();
    }
}
