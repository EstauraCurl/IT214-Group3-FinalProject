import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class DashboardFrame extends JFrame {

    private JLabel lblEmpCount, lblAttCount, lblPayrollCount;

    public DashboardFrame(String username, String role) {
        setTitle("Employee Payroll Management System - Dashboard");
        setSize(720, 470);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(15, 15));

        // --- Header ---
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(30, 58, 95));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

        JLabel lblTitle = new JLabel("Employee Payroll Management System");
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setFont(new Font("SansSerif", Font.BOLD, 20));

        JLabel lblUser = new JLabel("User: " + username + " (" + role + ")");
        lblUser.setForeground(new Color(200, 220, 240));

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        add(headerPanel, BorderLayout.NORTH);

        // --- Center: Stats + 4 Module Buttons ---
        JPanel centerPanel = new JPanel(new BorderLayout(15, 15));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(5, 20, 10, 20));

        JPanel statsPanel = new JPanel(new GridLayout(1, 3, 12, 12));
        lblEmpCount = createStatCard(statsPanel, "Total Employees");
        lblAttCount = createStatCard(statsPanel, "Attendance Records");
        lblPayrollCount = createStatCard(statsPanel, "Payroll Reports");
        centerPanel.add(statsPanel, BorderLayout.NORTH);

        JPanel menuPanel = new JPanel(new GridLayout(2, 2, 15, 15));
        JButton btnEmployees = createMenuButton("1. Employees Module", "Add, view, update, and delete employees");
        JButton btnAttendance = createMenuButton("2. Attendance Module", "Record and manage daily attendance");
        JButton btnRates = createMenuButton("3. Salary Rates & Workdays", "Manage daily rates and compute workdays");
        JButton btnPayroll = createMenuButton("4. Payroll Reports", "Compute salaries, deductions, and net pay");

        menuPanel.add(btnEmployees);
        menuPanel.add(btnAttendance);
        menuPanel.add(btnRates);
        menuPanel.add(btnPayroll);
        centerPanel.add(menuPanel, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);

        // --- Footer ---
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        JButton btnRefresh = new JButton("Refresh Counts");
        JButton btnLogout = new JButton("Logout");
        footerPanel.add(btnRefresh);
        footerPanel.add(btnLogout);
        add(footerPanel, BorderLayout.SOUTH);

        // --- Navigation Actions ---
        btnEmployees.addActionListener(e -> openModuleByName("PayrollApp", "Employees Module (Member 1)"));
        btnAttendance.addActionListener(e -> openModuleByName("AttendanceFrame", "Attendance Module (Member 2)"));
        btnRates.addActionListener(e -> openModuleByName("SalaryRatesFrame", "Salary Rates & Workdays (Member 3)"));
        btnPayroll.addActionListener(e -> openModuleByName("PayrollFrame", "Payroll Reports (Member 4)"));

        btnRefresh.addActionListener(e -> loadCounts());
        btnLogout.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                showLogin();
            }
        });

        loadCounts();
    }

    private JLabel createStatCard(JPanel parent, String title) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(10, 12, 10, 12)
        ));
        card.setBackground(new Color(245, 248, 252));

        JLabel lblHeading = new JLabel(title, SwingConstants.CENTER);
        lblHeading.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JLabel lblValue = new JLabel("0", SwingConstants.CENTER);
        lblValue.setFont(new Font("SansSerif", Font.BOLD, 24));
        lblValue.setForeground(new Color(30, 58, 95));

        card.add(lblHeading, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        parent.add(card);
        return lblValue;
    }

    private JButton createMenuButton(String title, String subtitle) {
        JButton btn = new JButton("<html><center><b>" + title + "</b><br><font size='2' color='gray'>" + subtitle + "</font></center></html>");
        btn.setFont(new Font("SansSerif", Font.PLAIN, 14));
        btn.setFocusPainted(false);
        return btn;
    }

    private void loadCounts() {
        lblEmpCount.setText(String.valueOf(queryCount("SELECT COUNT(*) FROM employees")));
        lblAttCount.setText(String.valueOf(queryCount("SELECT COUNT(*) FROM attendance")));
        lblPayrollCount.setText(String.valueOf(queryCount("SELECT COUNT(*) FROM payroll")));
    }

    private int queryCount(String sql) {
        try (Connection con = DBConnection.getConnection();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException ignored) {
        }
        return 0;
    }

    private void openModuleByName(String className, String label) {
        try {
            Class<?> cls = Class.forName(className);
            JFrame frame = (JFrame) cls.getDeclaredConstructor().newInstance();
            frame.setVisible(true);
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(
                this,
                label + " (" + className + ".java) is not added to the project yet.",
                "Module Not Available",
                JOptionPane.INFORMATION_MESSAGE
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error opening " + label + ": " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public static void showLogin() {
        JFrame loginFrame = new JFrame("Login - Employee Payroll System");
        loginFrame.setSize(380, 230);
        loginFrame.setLocationRelativeTo(null);
        loginFrame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        loginFrame.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtUser = new JTextField(16);
        JPasswordField txtPass = new JPasswordField(16);
        JButton btnLogin = new JButton("Login");

        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; panel.add(txtUser, gbc);

        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; panel.add(txtPass, gbc);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        panel.add(btnLogin, gbc);

        loginFrame.add(panel);
        loginFrame.getRootPane().setDefaultButton(btnLogin);

        btnLogin.addActionListener(e -> {
            String user = txtUser.getText().trim();
            String pass = new String(txtPass.getPassword()).trim();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(loginFrame, "Please enter both username and password.", "Validation Warning", JOptionPane.WARNING_MESSAGE);
                return;
            }

            String sql = "SELECT username, role FROM users WHERE username = ? AND password = ?";
            try (Connection con = DBConnection.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {
                ps.setString(1, user);
                ps.setString(2, pass);

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        String loggedUser = rs.getString("username");
                        String role = rs.getString("role");
                        loginFrame.dispose();
                        new DashboardFrame(loggedUser, role).setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(loginFrame, "Invalid username or password!", "Login Failed", JOptionPane.ERROR_MESSAGE);
                        txtPass.setText("");
                    }
                }
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(loginFrame, "Database connection error: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        loginFrame.setVisible(true);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(DashboardFrame::showLogin);
    }
}