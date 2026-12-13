package com.auca.taxclearance;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.revenueofficer.RevenueOfficer;
import java.time.LocalDate;
public class TaxClearance implements Identifiable, Validatable {
    private String clearanceId;
    private RegisteredTaxpayer taxpayer;
    private LocalDate requestDate;
    private LocalDate expiryDate;
    private String status;
    private RevenueOfficer approvedBy;
    public TaxClearance(String clearanceId,RegisteredTaxpayer taxpayer,LocalDate requestDate,LocalDate expiryDate,String status,RevenueOfficer approvedBy){this.clearanceId=clearanceId;this.taxpayer=taxpayer;this.requestDate=requestDate;this.expiryDate=expiryDate;this.status=status;this.approvedBy=approvedBy;}
    public String getClearanceId(){return clearanceId;} public RegisteredTaxpayer getTaxpayer(){return taxpayer;} public LocalDate getRequestDate(){return requestDate;} public LocalDate getExpiryDate(){return expiryDate;} public String getStatus(){return status;} public RevenueOfficer getApprovedBy(){return approvedBy;}
    public void setClearanceId(String x){clearanceId=x;} public void setTaxpayer(RegisteredTaxpayer x){taxpayer=x;} public void setRequestDate(LocalDate x){requestDate=x;} public void setExpiryDate(LocalDate x){expiryDate=x;} public void setStatus(String x){status=x;} public void setApprovedBy(RevenueOfficer x){approvedBy=x;}
    public String getId(){return clearanceId;} public String getDisplayName(){return clearanceId+" "+taxpayer.getTin();} public boolean isActive(){return "APPROVED".equals(status);}
    public void validate() throws ValidationException {
        if(clearanceId==null||clearanceId.trim().isEmpty()) throw new ValidationException("Clearance ID is required.");
        if(taxpayer==null) throw new ValidationException("Taxpayer is required.");
        if(requestDate==null||requestDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid request date.");
        if(expiryDate==null||!expiryDate.isAfter(requestDate)) throw new ValidationException("Expiry must be after request date.");
        if(!"APPROVED".equals(status)&&!"DENIED".equals(status)) throw new ValidationException("Invalid clearance status.");
        if("APPROVED".equals(status)&&(approvedBy==null||!approvedBy.isActive())) throw new ValidationException("An active approving officer is required.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return clearanceId+" | "+taxpayer.getTin()+" | "+status+" | expires "+expiryDate;}
}
