import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class AttendanceFrame extends JFrame {

    private JComboBox<EmployeeItem> cmbEmployee;
    private JTextField txtDate, txtTimeIn, txtTimeOut, txtRemarks, txtSearch;
    private JComboBox<String> cmbStatus;
    private JTable tblAttendance;
    private DefaultTableModel tableModel;

    private int selectedAttendanceId = -1;

    public AttendanceFrame() {
        setTitle("Attendance Management - Member 2");
        setSize(920, 560);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        initComponents();
        loadEmployees();
        loadAttendance("");
    }

    private void initComponents() {
        // --- Top Form Panel ---
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Record / Manage Attendance"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 8, 5, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbEmployee = new JComboBox<>();
        txtDate = new JTextField(LocalDate.now().toString(), 12);
        cmbStatus = new JComboBox<>(new String[]{"Present", "Half-Day", "Absent"});
        txtTimeIn = new JTextField("08:00:00", 10);
        txtTimeOut = new JTextField("17:00:00", 10);
        txtRemarks = new JTextField(18);

        // Row 0
        gbc.gridx = 0; gbc.gridy = 0; formPanel.add(new JLabel("Employee:"), gbc);
        gbc.gridx = 1; gbc.gridy = 0; formPanel.add(cmbEmployee, gbc);
        gbc.gridx = 2; gbc.gridy = 0; formPanel.add(new JLabel("Date (YYYY-MM-DD):"), gbc);
        gbc.gridx = 3; gbc.gridy = 0; formPanel.add(txtDate, gbc);

        // Row 1
        gbc.gridx = 0; gbc.gridy = 1; formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.gridy = 1; formPanel.add(cmbStatus, gbc);
        gbc.gridx = 2; gbc.gridy = 1; formPanel.add(new JLabel("Time In (HH:MM:SS):"), gbc);
        gbc.gridx = 3; gbc.gridy = 1; formPanel.add(txtTimeIn, gbc);

        // Row 2
        gbc.gridx = 0; gbc.gridy = 2; formPanel.add(new JLabel("Remarks:"), gbc);
        gbc.gridx = 1; gbc.gridy = 2; formPanel.add(txtRemarks, gbc);
        gbc.gridx = 2; gbc.gridy = 2; formPanel.add(new JLabel("Time Out (HH:MM:SS):"), gbc);
        gbc.gridx = 3; gbc.gridy = 2; formPanel.add(txtTimeOut, gbc);

        // Buttons Row
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        JButton btnAdd = new JButton("Record Attendance");
        JButton btnUpdate = new JButton("Update");
        JButton btnDelete = new JButton("Delete");
        JButton btnClear = new JButton("Clear");

        btnPanel.add(btnAdd);
        btnPanel.add(btnUpdate);
        btnPanel.add(btnDelete);
        btnPanel.add(btnClear);

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formPanel.add(btnPanel, gbc);

        add(formPanel, BorderLayout.NORTH);

        // --- Center Search + Table Panel ---
        JPanel centerPanel = new JPanel(new BorderLayout(5, 5));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(0, 10, 10, 10));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        txtSearch = new JTextField(25);
        JButton btnSearch = new JButton("Search");
        JButton btnShowAll = new JButton("Show All");
        searchPanel.add(new JLabel("Search (Name, Date, or Status):"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnShowAll);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        String[] columns = {"ID", "Emp ID", "Employee Name", "Date", "Status", "Time In", "Time Out", "Remarks"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblAttendance = new JTable(tableModel);
        tblAttendance.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        centerPanel.add(new JScrollPane(tblAttendance), BorderLayout.CENTER);

        add(centerPanel, BorderLayout.CENTER);

        // --- Event Listeners ---
        cmbStatus.addActionListener(e -> {
            if ("Absent".equals(cmbStatus.getSelectedItem())) {
                txtTimeIn.setText("");
                txtTimeOut.setText("");
            } else if (txtTimeIn.getText().trim().isEmpty()) {
                txtTimeIn.setText("08:00:00");
                txtTimeOut.setText("17:00:00");
            }
        });

        btnAdd.addActionListener(e -> recordAttendance());
        btnUpdate.addActionListener(e -> updateAttendance());
        btnDelete.addActionListener(e -> deleteAttendance());
        btnClear.addActionListener(e -> clearForm());
        btnSearch.addActionListener(e -> loadAttendance(txtSearch.getText().trim()));
        btnShowAll.addActionListener(e -> {
            txtSearch.setText("");
            loadAttendance("");
        });

        tblAttendance.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                int row = tblAttendance.getSelectedRow();
                if (row >= 0) {
                    selectedAttendanceId = Integer.parseInt(tableModel.getValueAt(row, 0).toString());
                    int empId = Integer.parseInt(tableModel.getValueAt(row, 1).toString());
                    selectEmployeeById(empId);
                    txtDate.setText(tableModel.getValueAt(row, 3).toString());
                    cmbStatus.setSelectedItem(tableModel.getValueAt(row, 4).toString());
                    txtTimeIn.setText(tableModel.getValueAt(row, 5) != null ? tableModel.getValueAt(row, 5).toString() : "");
                    txtTimeOut.setText(tableModel.getValueAt(row, 6) != null ? tableModel.getValueAt(row, 6).toString() : "");
                    txtRemarks.setText(tableModel.getValueAt(row, 7) != null ? tableModel.getValueAt(row, 7).toString() : "");
                }
            }
        });
    }

    private void loadEmployees() {
        cmbEmployee.removeAllItems();
        String sql = "SELECT employee_id, full_name FROM employees ORDER BY full_name ASC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql);
             ResultSet rs = pst.executeQuery()) {
            while (rs.next()) {
                cmbEmployee.addItem(new EmployeeItem(rs.getInt("employee_id"), rs.getString("full_name")));
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading employees: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadAttendance(String keyword) {
        tableModel.setRowCount(0);
        String sql = "SELECT a.attendance_id, a.employee_id, e.full_name, a.attendance_date, " +
                     "a.status, a.time_in, a.time_out, a.remarks " +
                     "FROM attendance a " +
                     "JOIN employees e ON a.employee_id = e.employee_id " +
                     "WHERE e.full_name LIKE ? OR a.attendance_date LIKE ? OR a.status LIKE ? " +
                     "ORDER BY a.attendance_date DESC, a.attendance_id DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            String pattern = "%" + keyword + "%";
            pst.setString(1, pattern);
            pst.setString(2, pattern);
            pst.setString(3, pattern);

            try (ResultSet rs = pst.executeQuery()) {
                while (rs.next()) {
                    tableModel.addRow(new Object[]{
                        rs.getInt("attendance_id"),
                        rs.getInt("employee_id"),
                        rs.getString("full_name"),
                        rs.getDate("attendance_date"),
                        rs.getString("status"),
                        rs.getTime("time_in"),
                        rs.getTime("time_out"),
                        rs.getString("remarks")
                    });
                }
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading attendance: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void recordAttendance() {
        EmployeeItem emp = (EmployeeItem) cmbEmployee.getSelectedItem();
        if (emp == null) {
            JOptionPane.showMessageDialog(this, "No employee selected.");
            return;
        }

        Date dateVal = parseDate(txtDate.getText().trim());
        if (dateVal == null) return;

        Time timeInVal = parseTime(txtTimeIn.getText().trim(), "Time In");
        if (timeInVal == null && !txtTimeIn.getText().trim().isEmpty()) return;

        Time timeOutVal = parseTime(txtTimeOut.getText().trim(), "Time Out");
        if (timeOutVal == null && !txtTimeOut.getText().trim().isEmpty()) return;

        String sql = "INSERT INTO attendance (employee_id, attendance_date, status, time_in, time_out, remarks) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, emp.id);
            pst.setDate(2, dateVal);
            pst.setString(3, cmbStatus.getSelectedItem().toString());
            if (timeInVal != null) pst.setTime(4, timeInVal); else pst.setNull(4, Types.TIME);
            if (timeOutVal != null) pst.setTime(5, timeOutVal); else pst.setNull(5, Types.TIME);
            pst.setString(6, txtRemarks.getText().trim());

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Attendance recorded successfully!");
            clearForm();
            loadAttendance(txtSearch.getText().trim());
        } catch (SQLIntegrityConstraintViolationException dup) {
            JOptionPane.showMessageDialog(this, "Attendance for this employee on this date already exists.", "Duplicate Record", JOptionPane.WARNING_MESSAGE);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error recording attendance: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateAttendance() {
        if (selectedAttendanceId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record from the table first.");
            return;
        }

        EmployeeItem emp = (EmployeeItem) cmbEmployee.getSelectedItem();
        Date dateVal = parseDate(txtDate.getText().trim());
        if (emp == null || dateVal == null) return;

        Time timeInVal = parseTime(txtTimeIn.getText().trim(), "Time In");
        if (timeInVal == null && !txtTimeIn.getText().trim().isEmpty()) return;

        Time timeOutVal = parseTime(txtTimeOut.getText().trim(), "Time Out");
        if (timeOutVal == null && !txtTimeOut.getText().trim().isEmpty()) return;

        String sql = "UPDATE attendance SET employee_id = ?, attendance_date = ?, status = ?, " +
                     "time_in = ?, time_out = ?, remarks = ? WHERE attendance_id = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, emp.id);
            pst.setDate(2, dateVal);
            pst.setString(3, cmbStatus.getSelectedItem().toString());
            if (timeInVal != null) pst.setTime(4, timeInVal); else pst.setNull(4, Types.TIME);
            if (timeOutVal != null) pst.setTime(5, timeOutVal); else pst.setNull(5, Types.TIME);
            pst.setString(6, txtRemarks.getText().trim());
            pst.setInt(7, selectedAttendanceId);

            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Attendance updated successfully!");
            clearForm();
            loadAttendance(txtSearch.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating attendance: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deleteAttendance() {
        if (selectedAttendanceId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a record from the table first.");
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this, "Delete this attendance record?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
        if (confirm != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM attendance WHERE attendance_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, selectedAttendanceId);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Attendance deleted!");
            clearForm();
            loadAttendance(txtSearch.getText().trim());
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting attendance: " + ex.getMessage(), "DB Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void clearForm() {
        selectedAttendanceId = -1;
        txtDate.setText(LocalDate.now().toString());
        cmbStatus.setSelectedIndex(0);
        txtTimeIn.setText("08:00:00");
        txtTimeOut.setText("17:00:00");
        txtRemarks.setText("");
        tblAttendance.clearSelection();
    }

    private void selectEmployeeById(int empId) {
        for (int i = 0; i < cmbEmployee.getItemCount(); i++) {
            if (cmbEmployee.getItemAt(i).id == empId) {
                cmbEmployee.setSelectedIndex(i);
                break;
            }
        }
    }

    private Date parseDate(String text) {
        try {
            return Date.valueOf(LocalDate.parse(text));
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid Date format. Use YYYY-MM-DD (e.g., 2026-12-11).", "Input Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private Time parseTime(String text, String fieldName) {
        if (text.isEmpty()) return null;
        try {
            String normalized = text.length() == 5 ? text + ":00" : text; // Accepts HH:MM or HH:MM:SS
            return Time.valueOf(normalized);
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Invalid " + fieldName + " format. Use HH:MM:SS (e.g., 08:00:00).", "Input Error", JOptionPane.WARNING_MESSAGE);
            return null;
        }
    }

    private static class EmployeeItem {
        int id;
        String name;

        EmployeeItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return id + " - " + name;
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AttendanceFrame().setVisible(true));
    }
}