package com.stmarys.library.gui;

import com.stmarys.library.dao.MemberDAO;
import com.stmarys.library.model.Member;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;
import java.awt.*;
import java.util.List;

public class MemberPanel extends JPanel {

    private final MemberDAO memberDAO = new MemberDAO();
    private final DefaultTableModel tableModel;
    private final JTable memberTable;
    private final TableRowSorter<DefaultTableModel> sorter;

    private final JTextField idField;
    private final JTextField nameField;
    private final JTextField emailField;
    private final JComboBox<String> typeCombo;
    private final JTextField searchField;

    public MemberPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // ========== TOP: Search Panel ==========
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search Members"));

        searchField = new JTextField(20);
        JComboBox<String> searchBy = new JComboBox<>(new String[]{"Name", "Member ID"});
        JButton searchBtn = new JButton("Search");
        JButton clearBtn = new JButton("Clear");

        searchPanel.add(new JLabel("Search by: "));
        searchPanel.add(searchBy);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(clearBtn);

        add(searchPanel, BorderLayout.NORTH);

        // ========== CENTER: Table ==========
        String[] columns = {"Member ID", "Name", "Email", "Membership Type"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        memberTable = new JTable(tableModel);
        memberTable.setFont(new Font("SansSerif", Font.PLAIN, 13));
        memberTable.setRowHeight(25);
        memberTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        memberTable.getTableHeader().setFont(new Font("SansSerif", Font.BOLD, 13));
        memberTable.getTableHeader().setBackground(new Color(0, 102, 153));
        memberTable.getTableHeader().setForeground(Color.WHITE);

        sorter = new TableRowSorter<>(tableModel);
        memberTable.setRowSorter(sorter);

        JScrollPane scrollPane = new JScrollPane(memberTable);
        add(scrollPane, BorderLayout.CENTER);

        // ========== RIGHT: Form Panel ==========
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Member Details"));
        formPanel.setPreferredSize(new Dimension(280, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        idField = new JTextField(15);
        nameField = new JTextField(15);
        emailField = new JTextField(15);
        typeCombo = new JComboBox<>(new String[]{"Student", "Staff"});

        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Member ID:"), gbc);
        gbc.gridx = 1;
        formPanel.add(idField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1;
        formPanel.add(nameField, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Email:"), gbc);
        gbc.gridx = 1;
        formPanel.add(emailField, gbc);

        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Type:"), gbc);
        gbc.gridx = 1;
        formPanel.add(typeCombo, gbc);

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

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.insets = new Insets(15, 5, 5, 5);
        formPanel.add(buttonPanel, gbc);

        JButton clearFormBtn = new JButton("Clear Form");
        gbc.gridy = 5;
        gbc.insets = new Insets(5, 5, 5, 5);
        formPanel.add(clearFormBtn, gbc);

        add(formPanel, BorderLayout.EAST);

        // ========== Load Data ==========
        loadMembers();

        // ========== Event Listeners ==========

        memberTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int selectedRow = memberTable.getSelectedRow();
                if (selectedRow >= 0) {
                    int modelRow = memberTable.convertRowIndexToModel(selectedRow);
                    idField.setText(tableModel.getValueAt(modelRow, 0).toString());
                    nameField.setText(tableModel.getValueAt(modelRow, 1).toString());
                    emailField.setText(tableModel.getValueAt(modelRow, 2).toString());
                    typeCombo.setSelectedItem(tableModel.getValueAt(modelRow, 3).toString());
                    idField.setEditable(false);
                }
            }
        });

        addBtn.addActionListener(e -> addMember());
        updateBtn.addActionListener(e -> updateMember());
        deleteBtn.addActionListener(e -> deleteMember());
        refreshBtn.addActionListener(e -> {
            loadMembers();
            clearForm();
        });
        clearFormBtn.addActionListener(e -> clearForm());

        searchBtn.addActionListener(e -> {
            String query = searchField.getText().trim();
            String criteria = searchBy.getSelectedItem().toString();
            if (query.isEmpty()) {
                loadMembers();
                return;
            }
            searchMembers(query, criteria);
        });

        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadMembers();
        });
    }

    private void loadMembers() {
        tableModel.setRowCount(0);
        List<Member> members = memberDAO.getAllMembers();
        for (Member member : members) {
            tableModel.addRow(new Object[]{
                    member.getMemberId(),
                    member.getMemberName(),
                    member.getEmail(),
                    member.getMembershipType()
            });
        }
    }

    private void addMember() {
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Member ID is required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(idText);
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Member ID must be a number.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        // Email validation
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (memberDAO.getMemberById(memberId) != null) {
            JOptionPane.showMessageDialog(this, "A member with ID " + memberId + " already exists.", "Duplicate Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String type = typeCombo.getSelectedItem().toString();
        Member member = new Member(memberId, name, email, type);

        if (memberDAO.addMember(member)) {
            JOptionPane.showMessageDialog(this, "Member registered successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadMembers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to add member.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateMember() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a member to update.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int memberId;
        try {
            memberId = Integer.parseInt(idField.getText().trim());
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid Member ID.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        String name = nameField.getText().trim();
        String email = emailField.getText().trim();

        if (name.isEmpty() || email.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            JOptionPane.showMessageDialog(this, "Please enter a valid email address.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to update this member?", "Confirm Update",
                JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String type = typeCombo.getSelectedItem().toString();
        Member member = new Member(memberId, name, email, type);

        if (memberDAO.updateMember(member)) {
            JOptionPane.showMessageDialog(this, "Member updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadMembers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to update member.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteMember() {
        int selectedRow = memberTable.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Please select a member to delete.", "No Selection", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int modelRow = memberTable.convertRowIndexToModel(selectedRow);
        int memberId = (int) tableModel.getValueAt(modelRow, 0);
        String name = tableModel.getValueAt(modelRow, 1).toString();

        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete:\n\"" + name + "\" (ID: " + memberId + ")?",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm != JOptionPane.YES_OPTION) return;

        if (memberDAO.deleteMember(memberId)) {
            JOptionPane.showMessageDialog(this, "Member deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            loadMembers();
            clearForm();
        } else {
            JOptionPane.showMessageDialog(this, "Failed to delete member.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void searchMembers(String query, String criteria) {
        tableModel.setRowCount(0);
        List<Member> results;

        switch (criteria) {
            case "Name" -> results = memberDAO.searchByName(query);
            case "Member ID" -> {
                try {
                    int id = Integer.parseInt(query);
                    Member member = memberDAO.getMemberById(id);
                    results = member != null ? List.of(member) : List.of();
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(this, "Member ID must be a number.", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
            }
            default -> results = memberDAO.getAllMembers();
        }

        if (results.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No members found matching: " + query, "Search Result", JOptionPane.INFORMATION_MESSAGE);
            loadMembers();
            return;
        }

        for (Member member : results) {
            tableModel.addRow(new Object[]{
                    member.getMemberId(),
                    member.getMemberName(),
                    member.getEmail(),
                    member.getMembershipType()
            });
        }
    }

    private void clearForm() {
        idField.setText("");
        nameField.setText("");
        emailField.setText("");
        typeCombo.setSelectedIndex(0);
        idField.setEditable(true);
        memberTable.clearSelection();
    }
}
