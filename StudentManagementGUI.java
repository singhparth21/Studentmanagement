import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class StudentManagementGUI extends JFrame {

    // Database credentials
    static final String URL = "jdbc:mysql://localhost:3306/studentdb";
    static final String USER = "root";
    static final String PASSWORD = "1234";

    // Components
    private JTextField tfAddName, tfAddAge, tfAddCourse;
    private JTextField tfUpdID, tfUpdName, tfUpdAge, tfUpdCourse;
    private JTextField tfDelID;
    private JTable table;
    private DefaultTableModel tableModel;

    public StudentManagementGUI() {
        setTitle("Student Management System");
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        // Header
        JLabel header = new JLabel("Student Management System", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 28));
        header.setOpaque(true);
        header.setBackground(new Color(30, 58, 138)); // #1e3a8a
        header.setForeground(Color.WHITE);
        header.setBorder(new EmptyBorder(20, 0, 20, 0));
        add(header, BorderLayout.NORTH);

        // Main container panel
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BoxLayout(mainPanel, BoxLayout.Y_AXIS));
        mainPanel.setBackground(new Color(243, 244, 246)); // #f3f4f6
        mainPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
        add(new JScrollPane(mainPanel), BorderLayout.CENTER);

        // Add Student Panel
        mainPanel.add(createAddStudentPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // View Students Panel
        mainPanel.add(createViewStudentPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Update Student Panel
        mainPanel.add(createUpdateStudentPanel());
        mainPanel.add(Box.createRigidArea(new Dimension(0, 20)));

        // Delete Student Panel
        mainPanel.add(createDeleteStudentPanel());
    }

    private JPanel createAddStudentPanel() {
        JPanel panel = createCardPanel("Add Student");

        tfAddName = new JTextField(20);
        tfAddAge = new JTextField(20);
        tfAddCourse = new JTextField(20);

        JButton btnAdd = createButton("Add Student");
        btnAdd.addActionListener(e -> addStudent());

        panel.add(createFormRow("Name:", tfAddName));
        panel.add(createFormRow("Age:", tfAddAge));
        panel.add(createFormRow("Course:", tfAddCourse));
        panel.add(Box.createRigidArea(new Dimension(0,10)));
        panel.add(btnAdd);

        return panel;
    }

    private JPanel createViewStudentPanel() {
        JPanel panel = createCardPanel("All Students");

        JButton btnView = createButton("Load Students");
        btnView.addActionListener(e -> viewStudents());
        panel.add(btnView);
        panel.add(Box.createRigidArea(new Dimension(0,10)));

        tableModel = new DefaultTableModel(new String[]{"ID", "Name", "Age", "Course"}, 0);
        table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Arial", Font.PLAIN, 16));          // Table content
        table.getTableHeader().setFont(new Font("Arial", Font.BOLD, 16)); // Header
        table.setRowHeight(25);

        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane);

        return panel;
    }

    private JPanel createUpdateStudentPanel() {
        JPanel panel = createCardPanel("Update Student");

        tfUpdID = new JTextField(20);
        tfUpdName = new JTextField(20);
        tfUpdAge = new JTextField(20);
        tfUpdCourse = new JTextField(20);

        JButton btnUpdate = createButton("Update Student");
        btnUpdate.addActionListener(e -> updateStudent());

        panel.add(createFormRow("Student ID:", tfUpdID));
        panel.add(createFormRow("New Name:", tfUpdName));
        panel.add(createFormRow("New Age:", tfUpdAge));
        panel.add(createFormRow("New Course:", tfUpdCourse));
        panel.add(Box.createRigidArea(new Dimension(0,10)));
        panel.add(btnUpdate);

        return panel;
    }

    private JPanel createDeleteStudentPanel() {
        JPanel panel = createCardPanel("Delete Student");

        tfDelID = new JTextField(20);

        JButton btnDelete = createButton("Delete Student");
        btnDelete.addActionListener(e -> deleteStudent());

        panel.add(createFormRow("Student ID:", tfDelID));
        panel.add(Box.createRigidArea(new Dimension(0,10)));
        panel.add(btnDelete);

        return panel;
    }

    private JPanel createCardPanel(String title) {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setForeground(new Color(30, 58, 138)); // #1e3a8a
        lblTitle.setAlignmentX(Component.LEFT_ALIGNMENT);
        panel.add(lblTitle);
        panel.add(Box.createRigidArea(new Dimension(0, 10)));

        return panel;
    }

    private JPanel createFormRow(String label, JTextField textField) {
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        row.setBackground(Color.WHITE);
        JLabel lbl = new JLabel(label);
        lbl.setPreferredSize(new Dimension(150, 30));
        lbl.setFont(new Font("Arial", Font.PLAIN, 18));
        textField.setFont(new Font("Arial", Font.PLAIN, 18));
        textField.setPreferredSize(new Dimension(250, 30));
        row.add(lbl);
        row.add(textField);
        return row;
    }

    private JButton createButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(30, 58, 138)); // #1e3a8a
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 18));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        return button;
    }

    private void addStudent() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver"); // Ensure driver is loaded
            String query = "INSERT INTO students (name, age, course) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, tfAddName.getText());
            pst.setInt(2, Integer.parseInt(tfAddAge.getText()));
            pst.setString(3, tfAddCourse.getText());
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Student added successfully!");
            clearAddFields();
        } catch (SQLException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void viewStudents() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");

            tableModel.setRowCount(0);
            while (rs.next()) {
                tableModel.addRow(new Object[]{
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getInt("age"),
                        rs.getString("course")
                });
            }
        } catch (SQLException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void updateStudent() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String query = "UPDATE students SET name=?, age=?, course=? WHERE id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, tfUpdName.getText());
            pst.setInt(2, Integer.parseInt(tfUpdAge.getText()));
            pst.setString(3, tfUpdCourse.getText());
            pst.setInt(4, Integer.parseInt(tfUpdID.getText()));

            int rows = pst.executeUpdate();
            if (rows > 0)
                JOptionPane.showMessageDialog(this, "Student updated successfully!");
            else
                JOptionPane.showMessageDialog(this, "Student ID not found.");
            clearUpdateFields();
        } catch (SQLException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteStudent() {
        try (Connection con = DriverManager.getConnection(URL, USER, PASSWORD)) {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String query = "DELETE FROM students WHERE id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setInt(1, Integer.parseInt(tfDelID.getText()));

            int rows = pst.executeUpdate();
            if (rows > 0)
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
            else
                JOptionPane.showMessageDialog(this, "Student ID not found.");
            clearDeleteFields();
        } catch (SQLException | ClassNotFoundException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void clearAddFields() {
        tfAddName.setText("");
        tfAddAge.setText("");
        tfAddCourse.setText("");
    }

    private void clearUpdateFields() {
        tfUpdID.setText("");
        tfUpdName.setText("");
        tfUpdAge.setText("");
        tfUpdCourse.setText("");
    }

    private void clearDeleteFields() {
        tfDelID.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new StudentManagementGUI().setVisible(true));
    }
}
