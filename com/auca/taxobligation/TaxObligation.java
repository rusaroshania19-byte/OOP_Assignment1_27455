package com.auca.taxobligation;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.exceptions.InvalidTaxPeriodException;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.taxtype.TaxType;
import java.time.LocalDate;
public class TaxObligation implements Identifiable, Validatable {
    private String obligationId;
    private RegisteredTaxpayer taxpayer;
    private TaxType taxType;
    private LocalDate periodStart;
    private LocalDate periodEnd;
    private LocalDate dueDate;
    public TaxObligation(String obligationId, RegisteredTaxpayer taxpayer, TaxType taxType, LocalDate periodStart, LocalDate periodEnd, LocalDate dueDate){this.obligationId=obligationId;this.taxpayer=taxpayer;this.taxType=taxType;this.periodStart=periodStart;this.periodEnd=periodEnd;this.dueDate=dueDate;}
    public String getObligationId(){return obligationId;} public RegisteredTaxpayer getTaxpayer(){return taxpayer;} public TaxType getTaxType(){return taxType;} public LocalDate getPeriodStart(){return periodStart;} public LocalDate getPeriodEnd(){return periodEnd;} public LocalDate getDueDate(){return dueDate;}
    public void setObligationId(String x){obligationId=x;} public void setTaxpayer(RegisteredTaxpayer x){taxpayer=x;} public void setTaxType(TaxType x){taxType=x;} public void setPeriodStart(LocalDate x){periodStart=x;} public void setPeriodEnd(LocalDate x){periodEnd=x;} public void setDueDate(LocalDate x){dueDate=x;}
    public String getId(){return obligationId;} public String getDisplayName(){return obligationId+" "+taxType.getTaxCode();} public boolean isActive(){return taxpayer.isActive()&&taxType.isActive();}
    public void validate() throws ValidationException {
        if(obligationId==null||obligationId.trim().isEmpty()) throw new ValidationException("Obligation ID is required.");
        if(taxpayer==null||taxType==null) throw new ValidationException("Taxpayer and tax type are required.");
        if(!taxpayer.isActive()||!taxType.isActive()) throw new ValidationException("Taxpayer and tax type must be active.");
        if(periodStart==null||periodEnd==null||dueDate==null) throw new ValidationException("All obligation dates are required.");
        if(periodStart.isAfter(periodEnd)) throw new InvalidTaxPeriodException("Period start cannot be after period end.");
        if(dueDate.isBefore(periodEnd)) throw new InvalidTaxPeriodException("Due date cannot precede period end.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return obligationId+" | "+taxpayer.getTin()+" | "+taxType.getTaxCode()+" | "+periodStart+" to "+periodEnd+" | due "+dueDate;}
}
