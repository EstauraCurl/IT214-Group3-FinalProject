// OOP PILLAR 1: ENCAPSULATION (private fields + public getters/setters)
public class Employee {
    private int employeeId;
    private String fullName;
    private String position;
    private String department;

    public Employee(int employeeId, String fullName, String position, String department) {
        this.employeeId = employeeId;
        this.fullName = fullName;
        this.position = position;
        this.department = department;
    }

    public int getEmployeeId() { return employeeId; }
    public void setEmployeeId(int employeeId) { this.employeeId = employeeId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }

    @Override
    public String toString() {
        return employeeId + " - " + fullName;
    }
}
