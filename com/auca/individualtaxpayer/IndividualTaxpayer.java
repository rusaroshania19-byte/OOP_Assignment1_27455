package com.auca.individualtaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class IndividualTaxpayer extends RegisteredTaxpayer {
    private String nationalId;
    private String occupation;
    private String businessName;
    private LocalDate businessStartDate;
    private BigDecimal annualTurnover;
    private boolean resident;

    public IndividualTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth,
                              String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice,
                              String nationalId, String occupation, String businessName, LocalDate businessStartDate, BigDecimal annualTurnover, boolean resident) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.nationalId = nationalId;
        this.occupation = occupation;
        this.businessName = businessName;
        this.businessStartDate = businessStartDate;
        this.annualTurnover = annualTurnover;
        this.resident = resident;
    }

    public String getNationalId() { return nationalId; }
    public String getOccupation() { return occupation; }
    public String getBusinessName() { return businessName; }
    public LocalDate getBusinessStartDate() { return businessStartDate; }
    public BigDecimal getAnnualTurnover() { return annualTurnover; }
    public boolean isResident() { return resident; }
    public void setNationalId(String nationalId) { this.nationalId = nationalId; }
    public void setOccupation(String occupation) { this.occupation = occupation; }
    public void setBusinessName(String businessName) { this.businessName = businessName; }
    public void setBusinessStartDate(LocalDate businessStartDate) { this.businessStartDate = businessStartDate; }
    public void setAnnualTurnover(BigDecimal annualTurnover) { this.annualTurnover = annualTurnover; }
    public void setResident(boolean resident) { this.resident = resident; }
    public void validate() throws ValidationException {
        if (nationalId == null || !nationalId.matches("\\d{16}")) throw new ValidationException("National ID must be exactly 16 digits.");
        if (occupation == null || occupation.trim().length() < 2) throw new ValidationException("Occupation is required.");
        if (businessName == null || businessName.trim().length() < 2) throw new ValidationException("Business name is required.");
        if (businessStartDate == null || !businessStartDate.isBefore(getRegistrationDate())) throw new ValidationException("Business start date must precede registration.");
        if (annualTurnover == null || annualTurnover.signum() < 0) throw new ValidationException("Annual turnover cannot be negative.");
    }
    public void printDetails() { System.out.println(getSummary()); }
    public String getDisplayName() { return getFirstName() + " " + getLastName(); }
    public String getSummary() { return "Individual " + getTin() + " - " + getDisplayName(); }
    public boolean isActive() { return "ACTIVE".equalsIgnoreCase(getTaxpayerStatus()); }
}
