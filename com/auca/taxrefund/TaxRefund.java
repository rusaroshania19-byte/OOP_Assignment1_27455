package com.auca.taxrefund;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.time.LocalDate;
public class TaxRefund implements Identifiable, Validatable {
    private String refundId;
    private RegisteredTaxpayer taxpayer;
    private TaxAssessment assessment;
    private BigDecimal requestedAmount;
    private LocalDate requestDate;
    private String status;
    public TaxRefund(String refundId,RegisteredTaxpayer taxpayer,TaxAssessment assessment,BigDecimal requestedAmount,LocalDate requestDate,String status){this.refundId=refundId;this.taxpayer=taxpayer;this.assessment=assessment;this.requestedAmount=requestedAmount;this.requestDate=requestDate;this.status=status;}
    public String getRefundId(){return refundId;} public RegisteredTaxpayer getTaxpayer(){return taxpayer;} public TaxAssessment getAssessment(){return assessment;} public BigDecimal getRequestedAmount(){return requestedAmount;} public LocalDate getRequestDate(){return requestDate;} public String getStatus(){return status;}
    public void setRefundId(String x){refundId=x;} public void setTaxpayer(RegisteredTaxpayer x){taxpayer=x;} public void setAssessment(TaxAssessment x){assessment=x;} public void setRequestedAmount(BigDecimal x){requestedAmount=x;} public void setRequestDate(LocalDate x){requestDate=x;} public void setStatus(String x){status=x;}
    public String getId(){return refundId;} public String getDisplayName(){return refundId+" "+taxpayer.getTin();} public boolean isActive(){return "PENDING".equals(status)||"APPROVED".equals(status);}
    public void validate() throws ValidationException {
        if(refundId==null||refundId.trim().isEmpty()) throw new ValidationException("Refund ID is required.");
        if(taxpayer==null||assessment==null) throw new ValidationException("Taxpayer and assessment are required.");
        if(requestedAmount==null||requestedAmount.signum()<0) throw new ValidationException("Requested refund cannot be negative.");
        if(requestDate==null||requestDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid refund request date.");
        if(!"PENDING".equals(status)&&!"APPROVED".equals(status)&&!"REJECTED".equals(status)) throw new ValidationException("Invalid refund status.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return refundId+" | "+taxpayer.getTin()+" | "+assessment.getAssessmentId()+" | "+requestedAmount+" | "+status;}
}
