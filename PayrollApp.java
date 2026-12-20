import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

// Inherits from BaseModuleFrame (Inheritance + Abstraction)
public class PayrollApp extends BaseModuleFrame {

    private JTextField txtFullName, txtPosition, txtDepartment, txtSearch;
    private JTable table;
    private DefaultTableModel model;
    private int selectedEmployeeId = -1;

    public PayrollApp() {
        super("Employee Management - Member 1", 820, 520);
        initComponents();
        loadData("");
    }

    @Override
    protected void initComponents() {
        // --- Top Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Manage Employee Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtFullName = new JTextField(20);
        txtPosition = new JTextField(18);
        txtDepartment = new JTextField(18);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(txtFullName, gbc);
        gbc.gridx = 2; gbc.gridy = 0; formPanel.add(new JLabel("Position:"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; formPanel.add(txtPosition, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(txtDepartment, gbc);

        // Action Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnAdd = new JButton("Add Employee");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);
        add(formPanel, BorderLayout.NORTH);

        // --- Center Search + Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(24);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search (Name, Position, or Dept):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
            new String[]{"Employee ID", "Full Name", "Position", "Department"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        table = new JTable(model);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centerPanel.add(new JScrollPane(table), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // --- Listeners ---
        btnAdd.addActionListener(e -> addEmployee());
        btnUpdate.addActionListener(e -> updateEmployee());
        btnDelete.addActionListener(e -> deleteEmployee());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadData("");
        });

        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row >= 0) {
                    selectedEmployeeId = Integer.parseInt(model.getValueAt(row, 0).toString());
                    txtFullName.setText(model.getValueAt(row, 1).toString());
                    txtPosition.setText(model.getValueAt(row, 2).toString());
                    txtDepartment.setText(model.getValueAt(row, 3).toString());
                }
            }
        });
    }

    @Override
    protected void loadData(String keyword) {
        model.setRowCount(0);
        List<Employee> employees = new ArrayList<>();
        String sql = "SELECT employee_id, full_name, position, department FROM employees " +
                     "WHERE full_name LIKE ? OR position LIKE ? OR department LIKE ? " +
                     "ORDER BY employee_id ASC";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            ps.setString(3, pattern);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    // Uses Employee model class (Encapsulation)
                    employees.add(new Employee(
                        rs.getInt("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("position"),
                        rs.getString("department")
                    ));
                }
            }

            for (Employee emp : employees) {
                model.addRow(new Object[]{
                    emp.getEmployeeId(),
                    emp.getFullName(),
                    emp.getPosition(),
                    emp.getDepartment()
                });
            }
        } catch (SQLException ex) {
            showError("Database error loading employees: " + ex.getMessage());
        }
    }

    private void addEmployee() {
        String name = txtFullName.getText().trim();
        String position = txtPosition.getText().trim();
        String dept = txtDepartment.getText().trim();

        if (name.isEmpty() || position.isEmpty() || dept.isEmpty()) {
            showWarning("Please fill in Full Name, Position, and Department.");
            return;
        }

        Employee emp = new Employee(0, name, position, dept);
        String sql = "INSERT INTO employees (full_name, position, department) VALUES (?, ?, ?)";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emp.getFullName());
            ps.setString(2, emp.getPosition());
            ps.setString(3, emp.getDepartment());
            ps.executeUpdate();

            showSuccess("Employee added successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error adding employee: " + ex.getMessage());
        }
    }

    private void updateEmployee() {
        if (selectedEmployeeId == -1) {
            showWarning("Please select an employee from the table first.");
            return;
        }

        String name = txtFullName.getText().trim();
        String position = txtPosition.getText().trim();
        String dept = txtDepartment.getText().trim();

        if (name.isEmpty() || position.isEmpty() || dept.isEmpty()) {
            showWarning("Full Name, Position, and Department cannot be empty.");
            return;
        }

        Employee emp = new Employee(selectedEmployeeId, name, position, dept);
        String sql = "UPDATE employees SET full_name = ?, position = ?, department = ? WHERE employee_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, emp.getFullName());
            ps.setString(2, emp.getPosition());
            ps.setString(3, emp.getDepartment());
            ps.setInt(4, emp.getEmployeeId());
            ps.executeUpdate();

            showSuccess("Employee updated successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error updating employee: " + ex.getMessage());
        }
    }

    private void deleteEmployee() {
        if (selectedEmployeeId == -1) {
            showWarning("Please select an employee from the table first.");
            return;
        }

        if (!confirmAction("Delete this employee? Related attendance, rate, and payroll records will also be removed.")) {
            return;
        }

        String sql = "DELETE FROM employees WHERE employee_id = ?";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, selectedEmployeeId);
            ps.executeUpdate();

            showSuccess("Employee deleted successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error deleting employee: " + ex.getMessage());
        }
    }

    @Override
    protected void clearForm() {
        selectedEmployeeId = -1;
        txtFullName.setText("");
        txtPosition.setText("");
        txtDepartment.setText("");
        table.clearSelection();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PayrollApp().setVisible(true));
    }
}