import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class LibraryManagementSystem extends JFrame {
    private JTable table;
    private DefaultTableModel model;
    private JTextField idField, nameField;
    private JButton addBtn, issueBtn, returnBtn, refreshBtn;
    private Connection conn;

    public LibraryManagementSystem() {
        setTitle("Library Management System");
        setSize(650, 400);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        // Database connection
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/library", "root", "D$ai1919");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Connection Failed: " + e.getMessage());
            System.exit(0);
        }

        // Table setup
        model = new DefaultTableModel(new String[]{"ID", "Book Name", "Status"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Input panel
        JPanel panel = new JPanel();
        panel.add(new JLabel("Book ID:"));
        idField = new JTextField(5);
        panel.add(idField);
        panel.add(new JLabel("Book Name:"));
        nameField = new JTextField(15);
        panel.add(nameField);

        addBtn = new JButton("Add");
        issueBtn = new JButton("Issue");
        returnBtn = new JButton("Return");
        refreshBtn = new JButton("Refresh");

        panel.add(addBtn);
        panel.add(issueBtn);
        panel.add(returnBtn);
        panel.add(refreshBtn);

        add(panel, BorderLayout.SOUTH);

        // Button actions
        addBtn.addActionListener(e -> addBook());
        issueBtn.addActionListener(e -> issueBook());
        returnBtn.addActionListener(e -> returnBook());
        refreshBtn.addActionListener(e -> loadBooks());

        loadBooks();
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setVisible(true);
    }

    private void loadBooks() {
        try {
            model.setRowCount(0); // Clear table
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM books ORDER BY id");
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("status")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading books: " + e.getMessage());
        }
    }

    private void addBook() {
        String idText = idField.getText().trim();
        String name = nameField.getText().trim();

        if (idText.isEmpty() || name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please enter both Book ID and Name!");
            return;
        }

        try {
            int id = Integer.parseInt(idText);
            PreparedStatement ps = conn.prepareStatement("INSERT INTO books(id, name, status) VALUES(?, ?, 'available')");
            ps.setInt(1, id);
            ps.setString(2, name);
            ps.executeUpdate();
            JOptionPane.showMessageDialog(this, "Book Added Successfully!");
            loadBooks();
            idField.setText("");
            nameField.setText("");
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number!");
        } catch (SQLIntegrityConstraintViolationException e) {
            JOptionPane.showMessageDialog(this, "Book ID already exists!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    private void issueBook() {
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Book ID to issue!");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE books SET status='issued' WHERE id=? AND status='available'");
            ps.setInt(1, id);
            int updated = ps.executeUpdate();
            if (updated > 0) JOptionPane.showMessageDialog(this, "Book Issued Successfully!");
            else JOptionPane.showMessageDialog(this, "Book Not Available or Already Issued!");
            loadBooks();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    private void returnBook() {
        String idText = idField.getText().trim();
        if (idText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Enter Book ID to return!");
            return;
        }
        try {
            int id = Integer.parseInt(idText);
            PreparedStatement ps = conn.prepareStatement(
                    "UPDATE books SET status='available' WHERE id=? AND status='issued'");
            ps.setInt(1, id);
            int updated = ps.executeUpdate();
            if (updated > 0) JOptionPane.showMessageDialog(this, "Book Returned Successfully!");
            else JOptionPane.showMessageDialog(this, "Invalid Book ID or Book Not Issued!");
            loadBooks();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Book ID must be a number!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(LibraryManagementSystem::new);
    }
}
