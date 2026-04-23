import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;

public class main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginPage().setVisible(true));
    }
}

class LoginPage extends JFrame {
    private final JTextField userText = new JTextField();
    private final JPasswordField passText = new JPasswordField();

    LoginPage() {
        setTitle("Phone Book - Login");
        setSize(420, 240);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        panel.add(new JLabel("Username:"));
        panel.add(userText);
        panel.add(new JLabel("Password:"));
        panel.add(passText);
        panel.add(new JLabel(""));

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        panel.add(loginButton);

        add(panel);
    }

    private void login() {
        String username = userText.getText().trim();
        String password = new String(passText.getPassword());

        if ("root".equals(username) && "root".equals(password)) {
            JOptionPane.showMessageDialog(this, "Login successful");
            new Dashboard(username).setVisible(true);
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Invalid username or password");
        }
    }
}

class Dashboard extends JFrame {
    private final ContactDAO dao = new ContactDAO();

    private final JTextField idField = new JTextField();
    private final JTextField firstNameField = new JTextField();
    private final JTextField lastNameField = new JTextField();
    private final JTextField locationField = new JTextField();
    private final JTextField phoneField = new JTextField();
    private final JTextField searchField = new JTextField();

    private final DefaultTableModel tableModel =
            new DefaultTableModel(new String[] {"ID", "First Name", "Last Name", "Location", "Phone"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable table = new JTable(tableModel);

    Dashboard(String username) {
        setTitle("Phone Book Dashboard - " + username);
        setSize(900, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        add(buildTopPanel(), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buildBottomPanel(), BorderLayout.SOUTH);

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                fillFormFromSelectedRow();
            }
        });

        refreshTable();
    }

    private JPanel buildTopPanel() {
        JPanel panel = new JPanel(new GridLayout(3, 4, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        idField.setEditable(false);

        panel.add(new JLabel("ID"));
        panel.add(new JLabel("First Name"));
        panel.add(new JLabel("Last Name"));
        panel.add(new JLabel("Location"));
        panel.add(idField);
        panel.add(firstNameField);
        panel.add(lastNameField);
        panel.add(locationField);
        panel.add(new JLabel("Phone"));
        panel.add(phoneField);
        panel.add(new JLabel("Search (name/location/phone)"));
        panel.add(searchField);

        return panel;
    }

    private JPanel buildBottomPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 6, 8, 8));
        panel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        JButton searchButton = new JButton("Search");
        JButton refreshButton = new JButton("Refresh");

        addButton.addActionListener(e -> addContact());
        updateButton.addActionListener(e -> updateContact());
        deleteButton.addActionListener(e -> deleteContact());
        clearButton.addActionListener(e -> clearForm());
        searchButton.addActionListener(e -> searchContacts());
        refreshButton.addActionListener(e -> refreshTable());

        panel.add(addButton);
        panel.add(updateButton);
        panel.add(deleteButton);
        panel.add(clearButton);
        panel.add(searchButton);
        panel.add(refreshButton);

        return panel;
    }

    private Contact readForm() {
        String firstName = firstNameField.getText().trim();
        String lastName = lastNameField.getText().trim();
        String location = locationField.getText().trim();
        String phone = phoneField.getText().trim();

        if (firstName.isEmpty()) {
            throw new IllegalArgumentException("First name is required");
        }
        if (phone.isEmpty()) {
            throw new IllegalArgumentException("Phone is required");
        }

        Contact c = new Contact();
        c.firstName = firstName;
        c.lastName = lastName;
        c.location = location;
        c.phone = phone;
        return c;
    }

    private void addContact() {
        try {
            Contact c = readForm();
            dao.insert(c);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Contact added");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void updateContact() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a contact first");
            return;
        }

        try {
            Contact c = readForm();
            c.cid = Integer.parseInt(idField.getText().trim());
            dao.update(c);
            refreshTable();
            JOptionPane.showMessageDialog(this, "Contact updated");
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void deleteContact() {
        if (idField.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Select a contact first");
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Delete selected contact?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            int cid = Integer.parseInt(idField.getText().trim());
            dao.delete(cid);
            refreshTable();
            clearForm();
            JOptionPane.showMessageDialog(this, "Contact deleted");
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void searchContacts() {
        String query = searchField.getText().trim();
        try {
            List<Contact> contacts = query.isEmpty() ? dao.findAll() : dao.search(query);
            fillTable(contacts);
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void refreshTable() {
        try {
            fillTable(dao.findAll());
        } catch (SQLException ex) {
            showSqlError(ex);
        }
    }

    private void fillTable(List<Contact> contacts) {
        tableModel.setRowCount(0);
        for (Contact c : contacts) {
            tableModel.addRow(new Object[] {c.cid, c.firstName, c.lastName, c.location, c.phone});
        }
    }

    private void clearForm() {
        idField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        locationField.setText("");
        phoneField.setText("");
        table.clearSelection();
    }

    private void fillFormFromSelectedRow() {
        int row = table.getSelectedRow();
        if (row < 0) {
            return;
        }

        idField.setText(String.valueOf(tableModel.getValueAt(row, 0)));
        firstNameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
        lastNameField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
        locationField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
        phoneField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
    }

    private void showSqlError(SQLException ex) {
        JOptionPane.showMessageDialog(
                this,
                "Database error: " + ex.getMessage()
                        + "\nCheck DB settings in ContactDAO (URL, user, password)."
        );
    }
}

class Contact {
    int cid;
    String firstName;
    String lastName;
    String location;
    String phone;
}

class ContactDAO {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/addressbook?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String DB_USER = "root";
    private static final String DB_PASS = "mysql";

    private Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
    }

    List<Contact> findAll() throws SQLException {
        String sql = "SELECT cid, firstName, lastname, location, phone FROM Contacts ORDER BY cid";
        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            List<Contact> contacts = new ArrayList<>();
            while (rs.next()) {
                contacts.add(map(rs));
            }
            return contacts;
        }
    }

    List<Contact> search(String keyword) throws SQLException {
        String like = "%" + keyword + "%";
        String sql = "SELECT cid, firstName, lastname, location, phone FROM Contacts "
                + "WHERE firstName LIKE ? OR lastname LIKE ? OR location LIKE ? OR phone LIKE ? ORDER BY cid";

        try (Connection con = getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, like);
            ps.setString(2, like);
            ps.setString(3, like);
            ps.setString(4, like);

            try (ResultSet rs = ps.executeQuery()) {
                List<Contact> contacts = new ArrayList<>();
                while (rs.next()) {
                    contacts.add(map(rs));
                }
                return contacts;
            }
        }
    }

    void insert(Contact c) throws SQLException {
        String sql = "INSERT INTO Contacts (firstName, lastname, location, phone) VALUES (?, ?, ?, ?)";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.firstName);
            ps.setString(2, c.lastName);
            ps.setString(3, c.location);
            ps.setString(4, c.phone);
            ps.executeUpdate();
        }
    }

    void update(Contact c) throws SQLException {
        String sql = "UPDATE Contacts SET firstName = ?, lastname = ?, location = ?, phone = ? WHERE cid = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.firstName);
            ps.setString(2, c.lastName);
            ps.setString(3, c.location);
            ps.setString(4, c.phone);
            ps.setInt(5, c.cid);
            ps.executeUpdate();
        }
    }

    void delete(int cid) throws SQLException {
        String sql = "DELETE FROM Contacts WHERE cid = ?";
        try (Connection con = getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, cid);
            ps.executeUpdate();
        }
    }

    private Contact map(ResultSet rs) throws SQLException {
        Contact c = new Contact();
        c.cid = rs.getInt("cid");
        c.firstName = rs.getString("firstName");
        c.lastName = rs.getString("lastname");
        c.location = rs.getString("location");
        c.phone = rs.getString("phone");
        return c;
    }
}