import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

// Inheritance + Abstraction: extends BaseModuleFrame
public class PayrollFrame extends BaseModuleFrame {

    private JComboBox<Employee> cmbEmployee;
    private JTextField txtStartDate, txtEndDate;
    private JTextField txtDaysWorked, txtDailyRate, txtBasicSalary;
    private JTextField txtAllowance, txtGrossSalary;
    private JTextField txtSSS, txtPhilHealth, txtPagIbig, txtOtherDed, txtTotalDed, txtNetPay;
    private JTextField txtSearch;
    private JLabel lblSummary;
    private JTable tblPayroll;
    private DefaultTableModel tableModel;

    private int selectedPayrollId = -1;

    public PayrollFrame() {
        super("Payroll & Reports Management - Member 4", 1050, 650);
        initComponents();
        loadEmployees();
        loadData("");
    }

    @Override
    protected void initComponents() {
        // --- Top Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Compute & Generate Payroll"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 8, 4, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbEmployee = new JComboBox<>();
        LocalDate now = LocalDate.now();
        txtStartDate = new JTextField(now.withDayOfMonth(1).toString(), 10);
        txtEndDate = new JTextField(now.toString(), 10);

        txtDaysWorked = createReadOnlyField();
        txtDailyRate = createReadOnlyField();
        txtBasicSalary = createReadOnlyField();

        txtAllowance = new JTextField("0.00", 10);
        txtGrossSalary = createReadOnlyField();

        txtSSS = new JTextField("0.00", 10);
        txtPhilHealth = new JTextField("0.00", 10);
        txtPagIbig = new JTextField("100.00", 10);
        txtOtherDed = new JTextField("0.00", 10);
        txtTotalDed = createReadOnlyField();
        txtNetPay = createReadOnlyField();
        txtNetPay.setFont(txtNetPay.getFont().deriveFont(Font.BOLD));

        // Row 0: Employee & Period
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Employee:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(cmbEmployee, gbc);
        gbc.gridx = 2; gbc.gridy = 0; formPanel.add(new JLabel("From (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; formPanel.add(txtStartDate, gbc);
        gbc.gridx = 4; gbc.gridy = 0; formPanel.add(new JLabel("To (YYYY-MM-DD):"), gbc);
        gbc.gridx = 5; gbc.gridy = 0; formPanel.add(txtEndDate, gbc);

        // Row 1: Workdays, Rate, Basic
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Days Worked:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(txtDaysWorked, gbc);
        gbc.gridx = 2; gbc.gridy = 1; formPanel.add(new JLabel("Daily Rate:"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; formPanel.add(txtDailyRate, gbc);
        gbc.gridx = 4; gbc.gridy = 1; formPanel.add(new JLabel("Basic Salary:"), gbc);
        gbc.gridx = 5; gbc.gridy = 1; formPanel.add(txtBasicSalary, gbc);

        // Row 2: Allowance & Gross
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("OT / Allowance:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(txtAllowance, gbc);
        gbc.gridx = 2; gbc.gridy = 2; formPanel.add(new JLabel("Gross Salary:"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; formPanel.add(txtGrossSalary, gbc);
        gbc.gridx = 4; gbc.gridy = 2; formPanel.add(new JLabel("Other Deductions:"), gbc);
        gbc.gridx = 5; gbc.gridy = 2; formPanel.add(txtOtherDed, gbc);

        // Row 3: Deductions
        gbc.gridx = 0; gbc.gridy = 3; formPanel.add(new JLabel("SSS:"), gbc);
        gbc.gridx = 1; gbc.gridy = 3; formPanel.add(txtSSS, gbc);
        gbc.gridx = 2; gbc.gridy = 3; formPanel.add(new JLabel("PhilHealth:"), gbc);
        gbc.gridx = 3; gbc.gridy = 3; formPanel.add(txtPhilHealth, gbc);
        gbc.gridx = 4; gbc.gridy = 3; formPanel.add(new JLabel("Pag-IBIG:"), gbc);
        gbc.gridx = 5; gbc.gridy = 3; formPanel.add(txtPagIbig, gbc);

        // Row 4: Totals
        gbc.gridx = 0; gbc.gridy = 4; formPanel.add(new JLabel("Total Deductions:"), gbc);
        gbc.gridx = 1; gbc.gridy = 4; formPanel.add(txtTotalDed, gbc);
        gbc.gridx = 2; gbc.gridy = 4; formPanel.add(new JLabel("NET PAY:"), gbc);
        gbc.gridx = 3; gbc.gridy = 4; formPanel.add(txtNetPay, gbc);

        // Buttons Row
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnCompute = new JButton("1. Compute Payroll");
        JButton btnSave = new JButton("2. Save Payroll Report");
        JButton btnPayslip = new JButton("View Payslip");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");
      btnPanel.add(btnCompute);
        btnPanel.add(btnSave);
        btnPanel.add(btnPayslip);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 6;
        formPanel.add(btnPanel, gbc);
        add(formPanel, BorderLayout.NORTH);

        // --- Center Search + Reports Table ---
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(25);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search Reports (Employee or Period):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);
        centerPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {
            "ID", "Emp ID", "Employee Name", "Pay Period", "Days",
            "Daily Rate", "Basic Salary", "Allowance", "Gross Salary",
            "Deductions", "Net Pay"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblPayroll = new JTable(tableModel);
        tblPayroll.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centerPanel.add(new JScrollPane(tblPayroll), BorderLayout.CENTER);

        lblSummary = new JLabel("Total Records: 0 | Total Gross: ₱0.00 | Total Deductions: ₱0.00 | Total Net Pay: ₱0.00");
        lblSummary.setFont(lblSummary.getFont().deriveFont(Font.BOLD));
        centerPanel.add(lblSummary, BorderLayout.SOUTH);

        add(centerPanel, BorderLayout.CENTER);

        // --- Event Listeners ---
        btnCompute.addActionListener(e -> computePayroll());
        btnSave.addActionListener(e -> savePayroll());
        btnPayslip.addActionListener(e -> viewPayslip());
        btnDelete.addActionListener(e -> deletePayroll());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadData(txtSearch.getText().trim()));
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadData("");
        });

        tblPayroll.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblPayroll.getSelectedRow();
                if (row >= 0) {
                    selectedPayrollId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                }
            }
        });
    }

    private JTextField createReadOnlyField() {
        JTextField field = new JTextField("0.00", 10);
        field.setEditable(false);
        field.setBackground(new Color(240, 240, 240));
        return field;
    }

    private void loadEmployees() {
        cmbEmployee.removeAllItems();
        String sql = "SELECT employee_id, full_name, position, department FROM employees ORDER BY full_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                // Uses shared Employee model class (Encapsulation)
                cmbEmployee.addItem(new Employee(
                    rs.getInt("employee_id"),
                    rs.getString("full_name"),
                    rs.getString("position"),
                    rs.getString("department")
                ));
            }
        } catch (SQLException ex) {
            showError("Error loading employees: " + ex.getMessage());
        }
    }

    private void computePayroll() {
        Employee emp = (Employee) cmbEmployee.getSelectedItem();
        if (emp == null) {
            showWarning("Please select an employee.");
            return;
        }

        Date startDate = parseDate(txtStartDate.getText().trim(), "Start Date");
        Date endDate = parseDate(txtEndDate.getText().trim(), "End Date");
        if (startDate == null || endDate == null) return;

        double daysWorked = 0.0;
        double dailyRate = 0.0;

        // 1. Get total workdays from Member 2's attendance table
        String sqlDays = "SELECT COALESCE(SUM(CASE " +
                         "WHEN status = 'Present' THEN 1.0 " +
                         "WHEN status = 'Half-Day' THEN 0.5 " +
                         "ELSE 0 END), 0) AS total_days " +
                         "FROM attendance WHERE employee_id = ? AND attendance_date BETWEEN ? AND ?";

        // 2. Get daily rate from Member 3's salary_rates table
        String sqlRate = "SELECT daily_rate FROM salary_rates WHERE employee_id = ?";

        try (Connection conn = DBConnection.getConnection()) {
            try (PreparedStatement pst = conn.prepareStatement(sqlDays)) {
                pst.setInt(1, emp.getEmployeeId());
                pst.setDate(2, startDate);
                pst.setDate(3, endDate);
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        daysWorked = rs.getDouble("total_days");
                    }
                }
            }

            try (PreparedStatement pst = conn.prepareStatement(sqlRate)) {
                pst.setInt(1, emp.getEmployeeId());
                try (ResultSet rs = pst.executeQuery()) {
                    if (rs.next()) {
                        dailyRate = rs.getDouble("daily_rate");
                    } else {
                        showWarning("No daily rate found for " + emp.getFullName() + " in salary_rates.");
                        return;
                    }
                }
            }
        } catch (SQLException ex) {
            showError("Error computing payroll: " + ex.getMessage());
            return;
        }

        double allowance = parseAmount(txtAllowance.getText().trim(), "OT / Allowance");
        double otherDed = parseAmount(txtOtherDed.getText().trim(), "Other Deductions");
        if (allowance < 0 || otherDed < 0) return;

        // 3. Calculate Basic Salary & Gross Salary
        double basicSalary = daysWorked * dailyRate;
        double grossSalary = basicSalary + allowance;

        // 4. Calculate Deductions (SSS 4.5%, PhilHealth 2.5%, Pag-IBIG default 100 if gross > 0)
        double sss = grossSalary > 0 ? Math.round(grossSalary * 0.045 * 100.0) / 100.0 : 0.0;
        double philHealth = grossSalary > 0 ? Math.round(grossSalary * 0.025 * 100.0) / 100.0 : 0.0;
        double pagIbig = grossSalary > 0 ? parseAmount(txtPagIbig.getText().trim(), "Pag-IBIG") : 0.0;
        if (pagIbig < 0) return;

        double totalDeductions = sss + philHealth + pagIbig + otherDed;
        double netPay = grossSalary - totalDeductions;

        txtDaysWorked.setText(String.format("%.2f", daysWorked));
        txtDailyRate.setText(String.format("%.2f", dailyRate));
        txtBasicSalary.setText(String.format("%.2f", basicSalary));
        txtGrossSalary.setText(String.format("%.2f", grossSalary));
        txtSSS.setText(String.format("%.2f", sss));
        txtPhilHealth.setText(String.format("%.2f", philHealth));
        txtPagIbig.setText(String.format("%.2f", pagIbig));
        txtTotalDed.setText(String.format("%.2f", totalDeductions));
        txtNetPay.setText(String.format("%.2f", netPay));
    }

    private void savePayroll() {
        Employee emp = (Employee) cmbEmployee.getSelectedItem();
        if (emp == null) {
            showWarning("Please select an employee.");
            return;
        }

        double basic = Double.parseDouble(txtBasicSalary.getText());
        double gross = Double.parseDouble(txtGrossSalary.getText());
        if (gross <= 0 && Double.parseDouble(txtDaysWorked.getText()) <= 0) {
            if (!confirmAction("Days worked is 0. Save anyway?")) return;
        }

        double allowance = parseAmount(txtAllowance.getText().trim(), "OT / Allowance");
        double sss = parseAmount(txtSSS.getText().trim(), "SSS");
        double philHealth = parseAmount(txtPhilHealth.getText().trim(), "PhilHealth");
        double pagIbig = parseAmount(txtPagIbig.getText().trim(), "Pag-IBIG");
        double otherDed = parseAmount(txtOtherDed.getText().trim(), "Other Deductions");
        if (allowance < 0 || sss < 0 || philHealth < 0 || pagIbig < 0 || otherDed < 0) return;

        gross = basic + allowance;
        double totalDed = sss + philHealth + pagIbig + otherDed;
        double netPay = gross - totalDed;

        String payPeriod = txtStartDate.getText().trim() + " to " + txtEndDate.getText().trim();

        String sql = "INSERT INTO payroll (employee_id, pay_period, days_worked, daily_rate, basic_salary, " +
                     "overtime_allowance, gross_salary, sss_deduction, philhealth_deduction, pagibig_deduction, " +
                     "other_deductions, total_deductions, net_pay) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, emp.getEmployeeId());
            pst.setString(2, payPeriod);
            pst.setDouble(3, Double.parseDouble(txtDaysWorked.getText()));
            pst.setDouble(4, Double.parseDouble(txtDailyRate.getText()));
            pst.setDouble(5, basic);
            pst.setDouble(6, allowance);
            pst.setDouble(7, gross);
            pst.setDouble(8, sss);
            pst.setDouble(9, philHealth);
            pst.setDouble(10, pagIbig);
            pst.setDouble(11, otherDed);
            pst.setDouble(12, totalDed);
            pst.setDouble(13, netPay);

            pst.executeUpdate();
            showSuccess("Payroll report saved successfully!");
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error saving payroll: " + ex.getMessage());
        }
    }

    @Override
    protected void loadData(String keyword) {
        tableModel.setRowCount(0);
        double sumGross = 0, sumDed = 0, sumNet = 0;

        String sql = "SELECT p.payroll_id, p.employee_id, e.full_name, p.pay_period, p.days_worked, " +
                     "p.daily_rate, p.basic_salary, p.overtime_allowance, p.gross_salary, " +
                     "p.total_deductions, p.net_pay " +
                     "FROM payroll p JOIN employees e ON p.employee_id = e.employee_id " +
                     "WHERE e.full_name LIKE ? OR p.pay_period LIKE ? " +
                     "ORDER BY p.payroll_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    double gross = rs.getDouble("gross_salary");
                    double ded = rs.getDouble("total_deductions");
                    double net = rs.getDouble("net_pay");
                    sumGross += gross;
                    sumDed += ded;
                    sumNet += net;

                    tableModel.addRow(new Object[]{
                        rs.getInt("payroll_id"),
                        rs.getInt("employee_id"),
                        rs.getString("full_name"),
                        rs.getString("pay_period"),
                        String.format("%.2f", rs.getDouble("days_worked")),
                        String.format("%.2f", rs.getDouble("daily_rate")),
                        String.format("%.2f", rs.getDouble("basic_salary")),
                        String.format("%.2f", rs.getDouble("overtime_allowance")),
                        String.format("%.2f", gross),
                        String.format("%.2f", ded),
                        String.format("%.2f", net)
                    });
                }
            }
        } catch (SQLException ex) {
            showError("Error loading payroll reports: " + ex.getMessage());
        }

        lblSummary.setText(String.format(
            "Total Records: %d  |  Total Gross: ₱%.2f  |  Total Deductions: ₱%.2f  |  Total Net Pay: ₱%.2f",
            tableModel.getRowCount(), sumGross, sumDed, sumNet
        ));
    }

    private void viewPayslip() {
        int row = tblPayroll.getSelectedRow();
        if (row < 0) {
            showWarning("Select a payroll record from the table first.");
            return;
        }

        String payslip = String.format(
            "====================================\n" +
            "          EMPLOYEE PAYSLIP          \n" +
            "====================================\n" +
            "Payroll ID   : %s\n" +
            "Employee     : %s (ID: %s)\n" +
            "Pay Period   : %s\n" +
            "------------------------------------\n" +
            "Days Worked  : %s\n" +
            "Daily Rate   : ₱%s\n" +
            "Basic Salary : ₱%s\n" +
            "Allowance/OT : ₱%s\n" +
            "Gross Salary : ₱%s\n" +
            "------------------------------------\n" +
            "Total Ded.   : ₱%s\n" +
            "NET PAY      : ₱%s\n" +
            "====================================",
            tableModel.getValueAt(row, 0),
            tableModel.getValueAt(row, 2), tableModel.getValueAt(row, 1),
            tableModel.getValueAt(row, 3),
            tableModel.getValueAt(row, 4),
            tableModel.getValueAt(row, 5),
            tableModel.getValueAt(row, 6),
            tableModel.getValueAt(row, 7),
            tableModel.getValueAt(row, 8),
            tableModel.getValueAt(row, 9),
            tableModel.getValueAt(row, 10)
        );

        JTextArea area = new JTextArea(payslip);
        area.setFont(new Font("Monospaced", Font.PLAIN, 13));
        area.setEditable(false);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Payslip Report", JOptionPane.INFORMATION_MESSAGE);
    }

    private void deletePayroll() {
        if (selectedPayrollId == -1) {
            showWarning("Please select a record from the table first.");
            return;
        }
        if (!confirmAction("Delete this payroll record?")) return;

        String sql = "DELETE FROM payroll WHERE payroll_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, selectedPayrollId);
            pst.executeUpdate();
            selectedPayrollId = -1;
            showSuccess("Payroll record deleted successfully!");
            loadData(txtSearch.getText().trim());
        } catch (SQLException ex) {
            showError("Error deleting record: " + ex.getMessage());
        }
    }

    @Override
    protected void clearForm() {
        selectedPayrollId = -1;
        txtDaysWorked.setText("0.00");
        txtDailyRate.setText("0.00");
        txtBasicSalary.setText("0.00");
        txtAllowance.setText("0.00");
        txtGrossSalary.setText("0.00");
        txtSSS.setText("0.00");
        txtPhilHealth.setText("0.00");
        txtPagIbig.setText("100.00");
        txtOtherDed.setText("0.00");
        txtTotalDed.setText("0.00");
        txtNetPay.setText("0.00");
        tblPayroll.clearSelection();
    }

    private Date parseDate(String text, String fieldName) {
        try {
            return Date.valueOf(LocalDate.parse(text));
        } catch (DateTimeParseException e) {
            showWarning("Invalid " + fieldName + ". Use YYYY-MM-DD.");
            return null;
        }
    }

    private double parseAmount(String text, String fieldName) {
        try {
            double val = Double.parseDouble(text);
            if (val < 0) {
                showWarning(fieldName + " cannot be negative.");
                return -1;
            }
            return val;
        } catch (NumberFormatException e) {
            showWarning("Invalid number in " + fieldName + ".");
            return -1;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new PayrollFrame().setVisible(true));
    }
}