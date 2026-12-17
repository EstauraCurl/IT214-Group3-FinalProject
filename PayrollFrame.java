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
            try (PreparedStatement pst = conn.prep