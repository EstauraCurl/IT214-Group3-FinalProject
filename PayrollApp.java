

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class PayrollApp extends JFrame {

    JTextField empNo, firstName, lastName;
    JTable table;
    DefaultTableModel model;

    public PayrollApp() {
        setTitle("Employee Payroll System");
        setSize(600, 400);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        JPanel form = new JPanel(new GridLayout(4, 2));

        empNo = new JTextField();
        firstName = new JTextField();
        lastName = new JTextField();

        form.add(new JLabel("Employee No:"));
        form.add(empNo);

        form.add(new JLabel("First Name:"));
        form.add(firstName);

        form.add(new JLabel("Last Name:"));
        form.add(lastName);

        JButton add = new JButton("Add Employee");
        JButton delete = new JButton("Delete Selected");

        form.add(add);
        form.add(delete);

        add(form, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"ID", "Employee No", "First Name", "Last Name"}, 0
        );

        table = new JTable(model);
        add(new JScrollPane(table), BorderLayout.CENTER);

        add.addActionListener(e -> addEmployee());
        delete.addActionListener(e -> deleteEmployee());

        loadEmployees();

        setVisible(true);
    }

    void addEmployee() {
        try {
            Connection con = DBConnection.getConnection();

            String sql = "INSERT INTO employees " +
                "(employee_no, first_name, last_name) VALUES (?, ?, ?)";

            PreparedStatement ps = con.prepareStatement(sql);
            ps.setString(1, empNo.getText());
            ps.setString(2, firstName.getText());
            ps.setString(3, lastName.getText());

            ps.executeUpdate();

            JOptionPane.showMessageDialog(this, "Employee Added!");

            con.close();

            empNo.setText("");
            firstName.setText("");
            lastName.setText("");

            loadEmployees();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    void loadEmployees() {
        model.setRowCount(0);

        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();

            ResultSet rs = st.executeQuery(
                "SELECT employee_id, employee_no, first_name, last_name FROM employees"
            );

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("employee_id"),
                    rs.getString("employee_no"),
                    rs.getString("first_name"),
                    rs.getString("last_name")
                });
            }

            con.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    void deleteEmployee() {
        int row = table.getSelectedRow();

        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select an employee first.");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "DELETE FROM employees WHERE employee_id = ?"
            );

            ps.setInt(1, id);
            ps.executeUpdate();
            con.close();

            JOptionPane.showMessageDialog(this, "Employee Deleted!");
            loadEmployees();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage());
        }
    }

    public static void main(String[] args) {
        String username = JOptionPane.showInputDialog("Username:");

        JPasswordField password = new JPasswordField();

        int result = JOptionPane.showConfirmDialog(
            null, password, "Enter Password",
            JOptionPane.OK_CANCEL_OPTION
        );

        if ("admin".equals(username) &&
            result == JOptionPane.OK_OPTION &&
            "admin123".equals(new String(password.getPassword()))) {

            new PayrollApp();

        } else {
            JOptionPane.showMessageDialog(null, "Incorrect Login!");
        }
    }
}

