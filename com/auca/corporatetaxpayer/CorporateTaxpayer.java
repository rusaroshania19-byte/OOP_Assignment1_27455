package com.auca.corporatetaxpayer;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CorporateTaxpayer extends RegisteredTaxpayer {
    private String companyRegistrationNo;
    private String legalName;
    private LocalDate incorporationDate;
    private String businessSector;
    private String authorizedRepresentative;
    private BigDecimal annualTurnover;

    public CorporateTaxpayer(String partyId, String firstName, String lastName, String email, String phoneNumber, LocalDate dateOfBirth,
                             String tin, LocalDate registrationDate, String taxpayerStatus, String district, String sector, String taxOffice,
                             String companyRegistrationNo, String legalName, LocalDate incorporationDate, String businessSector, String authorizedRepresentative, BigDecimal annualTurnover) {
        super(partyId, firstName, lastName, email, phoneNumber, dateOfBirth, tin, registrationDate, taxpayerStatus, district, sector, taxOffice);
        this.companyRegistrationNo = companyRegistrationNo;
        this.legalName = legalName;
        this.incorporationDate = incorporationDate;
        this.businessSector = businessSector;
        this.authorizedRepresentative = authorizedRepresentative;
        this.annualTurnover = annualTurnover;
    }

    public String getCompanyRegistrationNo() { return companyRegistrationNo; }
    public String getLegalName() { return legalName; }
    public LocalDate getIncorporationDate() { return incorporationDate; }
    public String getBusinessSector() { return businessSector; }
    public String getAuthorizedRepresentative() { return authorizedRepresentative; }
    public BigDecimal getAnnualTurnover() { return annualTurnover; }
    public void setCompanyRegistrationNo(String companyRegistrationNo) { this.companyRegistrationNo = companyRegistrationNo; }
    public void setLegalName(String legalName) { this.legalName = legalName; }
    public void setIncorporationDate(LocalDate incorporationDate) { this.incorporationDate = incorporationDate; }
    public void setBusinessSector(String businessSector) { this.businessSector = businessSector; }
    public void setAuthorizedRepresentative(String authorizedRepresentative) { this.authorizedRepresentative = authorizedRepresentative; }
    public void setAnnualTurnover(BigDecimal annualTurnover) { this.annualTurnover = annualTurnover; }
    public void validate() throws ValidationException {
        if (companyRegistrationNo == null || !companyRegistrationNo.matches("[A-Z0-9-]{5,30}")) throw new ValidationException("Invalid company registration number.");
        if (legalName == null || legalName.trim().length() < 3 || legalName.trim().length() > 120) throw new ValidationException("Legal name must be 3-120 characters.");
        if (incorporationDate == null || !incorporationDate.isBefore(getRegistrationDate())) throw new ValidationException("Incorporation date must precede registration.");
        if (annualTurnover == null || annualTurnover.signum() < 0) throw new ValidationException("Annual turnover cannot be negative.");
    }
    public void printDetails() { System.out.println(getSummary()); }
    public String getDisplayName() { return legalName; }
    public String getSummary() { return "Corporate " + getTin() + " - " + legalName; }
    public boolean isActive() { return "ACTIVE".equalsIgnoreCase(getTaxpayerStatus()); }
}
