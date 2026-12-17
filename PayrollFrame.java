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
      