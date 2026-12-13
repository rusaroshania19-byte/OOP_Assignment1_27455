package com.auca.taxdeclaration;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.taxobligation.TaxObligation;
import java.math.BigDecimal;
import java.time.LocalDate;
public class TaxDeclaration implements Identifiable, Validatable {
    private String declarationId;
    private TaxObligation obligation;
    private LocalDate filingDate;
    private BigDecimal taxableAmount;
    private BigDecimal declaredTax;
    private String status;
    public TaxDeclaration(String declarationId,TaxObligation obligation,LocalDate filingDate,BigDecimal taxableAmount,BigDecimal declaredTax,String status){this.declarationId=declarationId;this.obligation=obligation;this.filingDate=filingDate;this.taxableAmount=taxableAmount;this.declaredTax=declaredTax;this.status=status;}
    public String getDeclarationId(){return declarationId;} public TaxObligation getObligation(){return obligation;} public LocalDate getFilingDate(){return filingDate;} public BigDecimal getTaxableAmount(){return taxableAmount;} public BigDecimal getDeclaredTax(){return declaredTax;} public String getStatus(){return status;}
    public void setDeclarationId(String x){declarationId=x;} public void setObligation(TaxObligation x){obligation=x;} public void setFilingDate(LocalDate x){filingDate=x;} public void setTaxableAmount(BigDecimal x){taxableAmount=x;} public void setDeclaredTax(BigDecimal x){declaredTax=x;} public void setStatus(String x){status=x;}
    public String getId(){return declarationId;} public String getDisplayName(){return declarationId+" "+obligation.getObligationId();} public boolean isActive(){return "FILED".equals(status)||"LATE".equals(status);}
    public void validate() throws ValidationException {
        if(declarationId==null||declarationId.trim().isEmpty()) throw new ValidationException("Declaration ID is required.");
        if(obligation==null) throw new ValidationException("Obligation is required.");
        if(filingDate==null||filingDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid filing date.");
        if(taxableAmount==null||taxableAmount.signum()<0) throw new ValidationException("Taxable amount cannot be negative.");
        if(declaredTax==null||declaredTax.signum()<0) throw new ValidationException("Declared tax cannot be negative.");
        if(!"FILED".equals(status)&&!"LATE".equals(status)&&!"REJECTED".equals(status)&&!"ASSESSED".equals(status)) throw new ValidationException("Invalid declaration status.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return declarationId+" | "+obligation.getObligationId()+" | "+filingDate+" | taxable "+taxableAmount+" | tax "+declaredTax+" | "+status;}
}
