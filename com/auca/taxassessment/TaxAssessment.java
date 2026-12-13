package com.auca.taxassessment;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.taxdeclaration.TaxDeclaration;
import java.math.BigDecimal;
import java.time.LocalDate;
public class TaxAssessment implements Identifiable, Validatable {
    private String assessmentId;
    private TaxDeclaration declaration;
    private BigDecimal assessedTax;
    private BigDecimal adjustmentAmount;
    private LocalDate assessmentDate;
    private String status;
    public TaxAssessment(String assessmentId,TaxDeclaration declaration,BigDecimal assessedTax,BigDecimal adjustmentAmount,LocalDate assessmentDate,String status){this.assessmentId=assessmentId;this.declaration=declaration;this.assessedTax=assessedTax;this.adjustmentAmount=adjustmentAmount;this.assessmentDate=assessmentDate;this.status=status;}
    public String getAssessmentId(){return assessmentId;} public TaxDeclaration getDeclaration(){return declaration;} public BigDecimal getAssessedTax(){return assessedTax;} public BigDecimal getAdjustmentAmount(){return adjustmentAmount;} public LocalDate getAssessmentDate(){return assessmentDate;} public String getStatus(){return status;}
    public void setAssessmentId(String x){assessmentId=x;} public void setDeclaration(TaxDeclaration x){declaration=x;} public void setAssessedTax(BigDecimal x){assessedTax=x;} public void setAdjustmentAmount(BigDecimal x){adjustmentAmount=x;} public void setAssessmentDate(LocalDate x){assessmentDate=x;} public void setStatus(String x){status=x;}
    public BigDecimal getTotal(){return assessedTax.add(adjustmentAmount);}
    public String getId(){return assessmentId;} public String getDisplayName(){return assessmentId+" "+declaration.getDeclarationId();} public boolean isActive(){return "CONFIRMED".equals(status);}
    public void validate() throws ValidationException {
        if(assessmentId==null||assessmentId.trim().isEmpty()) throw new ValidationException("Assessment ID is required.");
        if(declaration==null||"REJECTED".equals(declaration.getStatus())) throw new ValidationException("A valid declaration is required.");
        if(assessedTax==null||adjustmentAmount==null||getTotal().signum()<0) throw new ValidationException("Assessment total cannot be negative.");
        if(assessmentDate==null||assessmentDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid assessment date.");
        if(!"DRAFT".equals(status)&&!"CONFIRMED".equals(status)&&!"CANCELLED".equals(status)) throw new ValidationException("Invalid assessment status.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return assessmentId+" | "+declaration.getDeclarationId()+" | total "+getTotal()+" | "+status;}
}
