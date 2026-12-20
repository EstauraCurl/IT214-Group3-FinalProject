# Employee Payroll Management System (IT214 Final Project)

A Java Swing desktop application with MySQL (JDBC) integration that automates employee management, daily attendance tracking, salary rates, workdays calculation, and payroll report generation.

## Group 3 Members & Modules
- **Member 1 – Rye Bual** (`PayrollApp.java`, `DashboardFrame.java`): Login, Main Dashboard, Employees CRUD
- **Member 2 – Curl Ganuhay Estaura (Leader)** (`AttendanceFrame.java`, `DBConnection.java`): Attendance Management CRUD, Search, Database Setup
- **Member 3 – Rezza Mae Tac-an** (`SalaryRatesFrame.java`): Salary Rates & Workdays Calculation
- **Member 4 – James Ochea** (`PayrollFrame.java`): Payroll Computation, Deductions, Net Pay, Reports & Payslip

## Technologies Used
- **Language:** Java
- **GUI:** Java Swing
- **Database:** MySQL (XAMPP / phpMyAdmin)
- **Connectivity:** JDBC (`mysql-connector-j`)
- **Version Control:** Git & GitHub

## How to Run
1. Start **Apache** and **MySQL** in **XAMPP**.
2. Open `http://localhost/phpmyadmin` and import **`payroll_db.sql`**.
3. Place `mysql-connector-j-*.jar` inside a `lib/` folder (or add it to **Referenced Libraries** in VS Code).
4. Run **`DashboardFrame.java`** to launch the system.

## Default Login Accounts
- **Admin:** `admin` / `admin123`
- **HR Staff:** `hr` / `hr123`

## OOP Pillars Implemented
- **Encapsulation:** `Employee.java` (private fields with public getters/setters) and private Swing components
- **Inheritance:** `BaseModuleFrame` extends `JFrame`, and all module frames extend `BaseModuleFrame`
- **Abstraction:** `BaseModuleFrame` defines abstract methods (`initComponents`, `loadData`, `clearForm`)
- **Polymorphism:** Each module overrides those abstract methods with its own logic, and `Employee.toString()` overrides `Object.toString()`
