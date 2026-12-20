import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Inheritance + Abstraction: extends BaseModuleFrame
public class SalaryRatesFrame extends BaseModuleFrame {

    private JComboBox<Employee> cmbEmployee;
    private JTextField txtDailyRate, txtSearch;
    private JTable tblRates;
    private DefaultTableModel rateTableModel;

    // Workdays Calculator components
    private JComboBox<Employee> cmbWorkEmp;
    private JTextField txtStartDate, txtEndDate;
    private JLabel lblPresent, lblHalfDay, lblAbsent, lblTotalWorkdays, lblEstimatedPay;

    private int selectedRateId = -1;

    public SalaryRatesFrame() {
        super("Salary Rates & Workdays - Member 3", 920, 620);
        initComponents();
        loadEmployees();
        loadData("");
    }

    @Override
    protected void initComponents() {
        // --- Top Panel: Salary Rates Form ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Manage Employee Daily Rates"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbEmployee = new JComboBox<>();
        txtDailyRate = new JTextField(12);

        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Employee:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(cmbEmployee, gbc);
        gbc.gridx = 2; gbc.gridy = 0; formPanel.add(new JLabel("Daily Rate (PHP):"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; formPanel.add(txtDailyRate, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnAdd = new JButton("Add Rate");
        JButton btnUpdate = new JButton("Update Rate");
        JButton btnDelete = new JButton("Delete Rate");
        JButton btnClear = new JButton("Clear");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);
        add(formPanel, BorderLayout.NORTH);

        // --- Center Panel: Search + Salary Rates Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 5, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(24);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search (Name or Department):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"Rate ID", "Emp ID", "Employee Name", "Position", "Department", "Daily Rate (PHP)"};
        rateTableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRates = new JTable(rateTableModel);
        tblRates.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centerPanel.add(new JScrollPane(tblRates), BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // --- Bottom Panel: Workdays Calculator ---
        JPanel workPanel = new JPanel(new BorderLayout(8, 8));
        workPanel.setBorder(BorderFactory.createTitledBorder("Workdays Calculator (From Attendance Records)"));

        JPanel workInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        cmbWorkEmp = new JComboBox<>();
        LocalDate now = LocalDate.now();
        txtStartDate = new JTextField(now.withDayOfMonth(1).toString(), 10);
        txtEndDate = new JTextField(now.toString(), 10);
        JButton btnCalc = new JButton("Calculate Workdays");

        workInputPanel.add(new JLabel("Employee:"));
        workInputPanel.add(cmbWorkEmp);
        workInputPanel.add(new JLabel("From:"));
        workInputPanel.add(txtStartDate);
        workInputPanel.add(new JLabel("To:"));
        workInputPanel.add(txtEndDate);
        workInputPanel.add(btnCalc);
        workPanel.add(workInputPanel, BorderLayout.NORTH);

        JPanel resultPanel = new JPanel(new GridLayout(1, 5, 10, 5));
        resultPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 10, 10));
        lblPresent = createResultLabel("Present: 0", new Color(25, 110, 55));
        lblHalfDay = createResultLabel("Half-Day: 0", new Color(180, 110, 0));
        lblAbsent = createResultLabel("Absent: 0", new Color(175, 40, 40));
        lblTotalWorkdays = createResultLabel("Total Workdays: 0.0", new Color(30, 58, 95));
        lblEstimatedPay = createResultLabel("Est. Basic Pay: ₱0.00", new Color(30, 58, 95));

        resultPanel.add(lblPresent);
        resultPanel.add(lblHalfDay);
        resultPanel.add(lblAbsent);
        resultPanel.add(lblTotalWorkdays);
        resultPanel.add(lblEstimatedPay);
        workPanel.add(resultPanel, BorderLayout.CENTER);

        add(workPanel, BorderLayout.SOUTH);

        // --- Event Listeners ---
        btnAdd.addActionListener(e -> addRate());
        btnUpdate.addActionListener(e -> updateRate());
        btnDelete.addActionListener(e -> deleteRate());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadData("");
        });
        btnCalc.addActionListener(e -> calculateWorkdays());

        tblRates.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblRates.getSelectedRow();
                if (row >= 0) {
                    selectedRateId = Integer.parseInt(rateTableModel.getValueAt(row, 0).toString());
                    int empId = Integer.parseInt(rateTableModel.getValueAt(row, 1).toString());
                    selectEmployeeById(cmbEmployee, empId);
                    selectEmployeeById(cmbWorkEmp, empId);
                    txtDailyRate.setText(rateTableModel.getValueAt(row, 5).toString());
                }
            }
        });
    }

    private JLabel createResultLabel(String text, Color color) {
        JLabel label = new JLabel(text, SwingConstants.CENTER);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(color);
        label.setBorder(BorderFactory.createLineBorder(new Color(205, 205, 205)));
        return label;
    }

    private void loadEmployees() {
        cmbEmployee.removeAllItems();
        cmbWorkEmp.removeAllItems();
        String sql = "SELECT employee_id, full_name, position, department FROM employees ORDER BY full_name ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                // Uses shared Employee model class (Encapsulation)
                Employee emp = new Employee(
                    rs.getInt("employee_id"),
                    rs.getString("full_name"),
                    rs.getString("position"),
                    rs.getString("department")
                );
                cmbEmployee.addItem(emp);
                cmbWorkEmp.addItem(emp);
            }
        } catch (SQLException ex) {
            showError("Error loading employees: " + ex.getMessage());
        }
    }

    @Override
    protected void loadData(String keyword) {
        rateTableModel.setRowCount(0);
        String sql = "SELECT s.rate_id, s.employee_id, e.full_name, e.position, e.department, s.daily_rate " +
                     "FROM salary_rates s " +
                     "JOIN employees e ON s.employee_id = e.employee_id " +
                     "WHERE e.full_name LIKE ? OR e.department LIKE ? " +
                     "ORDER BY s.rate_id ASC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    rateTableModel.addRow(new Object[]{
                        rs.getInt("rate_id"),
                        rs.getInt("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("position"),
                        rs.getString("department"),
                        String.format("%.2f", rs.getDouble("daily_rate"))
                    });
                }
            }
        } catch (SQLException ex) {
            showError("Error loading salary rates: " + ex.getMessage());
        }
    }

    private void addRate() {
        Employee emp = (Employee) cmbEmployee.getSelectedItem();
        if (emp == null) {
            showWarning("No employee selected.");
            return;
        }

        double rate = parseRate(txtDailyRate.getText().trim());
        if (rate < 0) return;

        String sql = "INSERT INTO salary_rates (employee_id, daily_rate) VALUES (?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, emp.getEmployeeId());
            pst.setDouble(2, rate);
            pst.executeUpdate();

            showSuccess("Daily rate added successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLIntegrityConstraintViolationException dup) {
            showWarning("This employee already has a daily rate. Select them in the table and click Update Rate.");
        } catch (SQLException ex) {
            showError("Error adding daily rate: " + ex.getMessage());
        }
    }

    private void updateRate() {
        if (selectedRateId == -1) {
            showWarning("Please select a rate record from the table first.");
            return;
        }

        Employee emp = (Employee) cmbEmployee.getSelectedItem();
        if (emp == null) return;

        double rate = parseRate(txtDailyRate.getText().trim());
        if (rate < 0) return;

        String sql = "UPDATE salary_rates SET employee_id = ?, daily_rate = ? WHERE rate_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, emp.getEmployeeId());
            pst.setDouble(2, rate);
            pst.setInt(3, selectedRateId);
            pst.executeUpdate();

            showSuccess("Daily rate updated successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLIntegrityConstraintViolationException dup) {
            showWarning("Another rate record already exists for this employee.");
        } catch (SQLException ex) {
            showError("Error updating daily rate: " + ex.getMessage());
        }
    }

    private void deleteRate() {
        if (selectedRateId == -1) {
            showWarning("Please select a rate record from the table first.");
            return;
        }

        if (!confirmAction("Delete this salary rate record?")) return;

        String sql = "DELETE FROM salary_rates WHERE rate_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, selectedRateId);
            pst.executeUpdate();

            showSuccess("Salary rate deleted successfully!");
            clearForm();
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error deleting daily rate: " + ex.getMessage());
        }
    }

    private void calculateWorkdays() {
        Employee emp = (Employee) cmbWorkEmp.getSelectedItem();
        if (emp == null) {
            showWarning("Please select an employee.");
            return;
        }

        Date startDate = parseDate(txtStartDate.getText().trim(), "Start Date");
        Date endDate = parseDate(txtEndDate.getText().trim(), "End Date");
        if (startDate == null || endDate == null) return;

        if (endDate.before(startDate)) {
            showWarning("End Date cannot be earlier than Start Date.");
            return;
        }

        int presentCount = 0;
        int halfDayCount = 0;
        int absentCount = 0;
        double dailyRate = 0.0;

        String sqlAttendance = "SELECT status, COUNT(*) AS cnt FROM attendance " +
                               "WHERE employee_id = ? AND attendance_date BETWEEN ? AND ? " +
                               "GROUP BY status";
        String sqlRate = "SELECT daily_rate FROM salary_rates WHERE employee_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(sqlAttendance)) {
                pst.setInt(1, emp.getEmployeeId());
                pst.setDate(2, startDate);
                pst.setDate(3, endDate);
                try (ResultSet rs = pst.executeQuery()) {
                    while (rs.next()) {
                        String status = rs.getString("status");
                        int count = rs.getInt("cnt");
                        if ("Present".equals(status)) presentCount = count;
                        else if ("Half-Day".equals(status)) halfDayCount = count;
                        else if ("Absent".equals(status)) absentCount = count;
                    }
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(sqlRate)) {
                pst.setInt(1, emp.getEmployeeId());
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        dailyRate = rs.getDouble("daily_rate");
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Error calculating workdays: " + ex.getMessage());
            return;
        }

        // Present = 1.0 day, Half-Day = 0.5 day, Absent = 0.0 day
        double totalWorkdays = presentCount + (halfDayCount * 0.5);
        double estimatedPay = totalWorkdays * dailyRate;

        lblPresent.setText("Present: " + presentCount);
        lblHalfDay.setText("Half-Day: " + halfDayCount);
        lblAbsent.setText("Absent: " + absentCount);
        lblTotalWorkdays.setText(String.format("Total Workdays: %.1f", totalWorkdays));
        lblEstimatedPay.setText(String.format("Est. Basic Pay: ₱%.2f", estimatedPay));

        if (dailyRate == 0.0) {
            showWarning("Workdays calculated, but no daily rate is set yet for " + emp.getFullName() + ".");
        }
    }

    @Override
    protected void clearForm() {
        selectedRateId = -1;
        txtDailyRate.setText("");
        tblRates.clearSelection();
    }

    private void selectEmployeeById(JComboBox<Employee> combo, int empId) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).getEmployeeId() == empId) {
                combo.setSelectedIndex(i);
                break;
            }
        }
    }

    private double parseRate(String text) {
        try {
            double val = Double.parseDouble(text);
            if (val <= 0) {
                showWarning("Daily rate must be greater than 0.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            showWarning("Please enter a valid number for Daily Rate.");
            return -1;
        }
    }

    private Date parseDate(String text, String fieldName) {
        try {
            return Date.valueOf(LocalDate.parse(text));
        } catch (DateTimeParseException e) {
            showWarning("Invalid " + fieldName + ". Use YYYY-MM-DD (e.g., 2026-12-01).");
            return null;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new SalaryRatesFrame().setVisible(true));
    }
}
