package com.auca.revenueofficer;

import com.auca.abstracts.TaxParty;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class RevenueOfficer extends TaxParty {
    private String staffNumber;
    private String department;
    private String role;
    private LocalDate hireDate;
    private BigDecimal approvalLimit;
    private boolean active;

    public RevenueOfficer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth,
                          String staffNumber, String department, String role, LocalDate hireDate, BigDecimal approvalLimit, boolean active) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth);
        this.staffNumber = staffNumber;
        this.department = department;
        this.role = role;
        this.hireDate = hireDate;
        this.approvalLimit = approvalLimit;
        this.active = active;
    }

    public String getStaffNumber() { return staffNumber; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public LocalDate getHireDate() { return hireDate; }
    public BigDecimal getApprovalLimit() { return approvalLimit; }
    public boolean isOfficerActive() { return active; }
    public void setStaffNumber(String staffNumber) { this.staffNumber = staffNumber; }
    public void setDepartment(String department) { this.department = department; }
    public void setRole(String role) { this.role = role; }
    public void setHireDate(LocalDate hireDate) { this.hireDate = hireDate; }
    public void setApprovalLimit(BigDecimal approvalLimit) { this.approvalLimit = approvalLimit; }
    public void setActive(boolean active) { this.active = active; }
    public void validate() throws ValidationException {
        if (staffNumber == null || staffNumber.trim().isEmpty()) throw new ValidationException("Staff number is required.");
        if (department == null || department.trim().isEmpty()) throw new ValidationException("Department is required.");
        if (role == null || role.trim().isEmpty()) throw new ValidationException("Role is required.");
        if (hireDate == null || hireDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid hire date.");
        if (approvalLimit == null || approvalLimit.signum() < 0) throw new ValidationException("Approval limit cannot be negative.");
    }
    public void printDetails() { System.out.println(getSummary()); }
    public String getDisplayName() { return getFirstName() + " " + getLastName(); }
    public String getSummary() { return "Officer " + staffNumber + " - " + getDisplayName(); }
    public boolean isActive() { return active; }
}
