CREATE DATABASE IF NOT EXISTS payroll_db;
USE payroll_db;

-- 1. Users table (for Login authentication)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(100) NOT NULL,
    role VARCHAR(30) DEFAULT 'Admin'
);

INSERT IGNORE INTO users (username, password, role) VALUES
('admin', 'admin123', 'Admin'),
('hr', 'hr123', 'HR Staff');

-- 2. Employees table (Member 1 - Bual)
CREATE TABLE IF NOT EXISTS employees (
    employee_id INT AUTO_INCREMENT PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    position VARCHAR(80) NOT NULL,
    department VARCHAR(80) NOT NULL
);

INSERT IGNORE INTO employees (employee_id, full_name, position, department) VALUES
(1, 'Juan Dela Cruz', 'Cashier', 'Operations'),
(2, 'Maria Santos', 'Clerk', 'Admin'),
(3, 'Pedro Reyes', 'Technician', 'IT');

-- 3. Attendance table (Member 2 - Curl)
CREATE TABLE IF NOT EXISTS attendance (
    attendance_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    attendance_date DATE NOT NULL,
    status ENUM('Present', 'Half-Day', 'Absent') NOT NULL,
    time_in TIME NULL,
    time_out TIME NULL,
    remarks VARCHAR(150),
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE,
    UNIQUE KEY unique_emp_date (employee_id, attendance_date)
);

INSERT IGNORE INTO attendance (employee_id, attendance_date, status, time_in, time_out, remarks) VALUES
(1, '2026-12-01', 'Present', '08:00:00', '17:00:00', 'On time'),
(1, '2026-12-02', 'Half-Day', '08:00:00', '12:00:00', 'Personal errand'),
(2, '2026-12-01', 'Present', '08:00:00', '17:00:00', 'On time'),
(2, '2026-12-02', 'Absent', NULL, NULL, 'Sick leave'),
(3, '2026-12-01', 'Present', '08:00:00', '17:00:00', 'On time');

-- 4. Salary Rates table (Member 3)
CREATE TABLE IF NOT EXISTS salary_rates (
    rate_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL UNIQUE,
    daily_rate DECIMAL(10, 2) NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
);

INSERT IGNORE INTO salary_rates (employee_id, daily_rate) VALUES
(1, 550.00),
(2, 500.00),
(3, 600.00);

-- 5. Payroll Reports table (Member 4)
CREATE TABLE IF NOT EXISTS payroll (
    payroll_id INT AUTO_INCREMENT PRIMARY KEY,
    employee_id INT NOT NULL,
    pay_period VARCHAR(60) NOT NULL,
    days_worked DECIMAL(5, 2) NOT NULL,
    daily_rate DECIMAL(10, 2) NOT NULL,
    basic_salary DECIMAL(10, 2) NOT NULL,
    overtime_allowance DECIMAL(10, 2) DEFAULT 0.00,
    gross_salary DECIMAL(10, 2) NOT NULL,
    sss_deduction DECIMAL(10, 2) DEFAULT 0.00,
    philhealth_deduction DECIMAL(10, 2) DEFAULT 0.00,
    pagibig_deduction DECIMAL(10, 2) DEFAULT 0.00,
    other_deductions DECIMAL(10, 2) DEFAULT 0.00,
    total_deductions DECIMAL(10, 2) NOT NULL,
    net_pay DECIMAL(10, 2) NOT NULL,
    generated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
);

INSERT IGNORE INTO payroll (
    employee_id, pay_period, days_worked, daily_rate, basic_salary,
    overtime_allowance, gross_salary, sss_deduction, philhealth_deduction,
    pagibig_deduction, other_deductions, total_deductions, net_pay
) VALUES
(1, '2026-12-01 to 2026-12-15', 1.50, 550.00, 825.00, 0.00, 825.00, 37.13, 20.63, 100.00, 0.00, 157.76, 667.24);
