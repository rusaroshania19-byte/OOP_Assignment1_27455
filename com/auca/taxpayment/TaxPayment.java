package com.auca.taxpayment;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.taxassessment.TaxAssessment;
import java.math.BigDecimal;
import java.time.LocalDate;
public class TaxPayment implements Identifiable, Validatable {
    private String paymentId;
    private TaxAssessment assessment;
    private String paymentReference;
    private BigDecimal amount;
    private LocalDate paymentDate;
    private String paymentMethod;
    public TaxPayment(String paymentId,TaxAssessment assessment,String paymentReference,BigDecimal amount,LocalDate paymentDate,String paymentMethod){this.paymentId=paymentId;this.assessment=assessment;this.paymentReference=paymentReference;this.amount=amount;this.paymentDate=paymentDate;this.paymentMethod=paymentMethod;}
    public String getPaymentId(){return paymentId;} public TaxAssessment getAssessment(){return assessment;} public String getPaymentReference(){return paymentReference;} public BigDecimal getAmount(){return amount;} public LocalDate getPaymentDate(){return paymentDate;} public String getPaymentMethod(){return paymentMethod;}
    public void setPaymentId(String x){paymentId=x;} public void setAssessment(TaxAssessment x){assessment=x;} public void setPaymentReference(String x){paymentReference=x;} public void setAmount(BigDecimal x){amount=x;} public void setPaymentDate(LocalDate x){paymentDate=x;} public void setPaymentMethod(String x){paymentMethod=x;}
    public String getId(){return paymentId;} public String getDisplayName(){return paymentId+" "+paymentReference;} public boolean isActive(){return assessment!=null&&"CONFIRMED".equals(assessment.getStatus());}
    public void validate() throws ValidationException {
        if(paymentId==null||paymentId.trim().isEmpty()) throw new ValidationException("Payment ID is required.");
        if(assessment==null||!"CONFIRMED".equals(assessment.getStatus())) throw new ValidationException("Confirmed assessment is required.");
        if(paymentReference==null||paymentReference.trim().isEmpty()) throw new ValidationException("Payment reference is required.");
        if(amount==null||amount.signum()<=0) throw new ValidationException("Payment amount must be greater than zero.");
        if(paymentDate==null||paymentDate.isAfter(LocalDate.now())) throw new ValidationException("Invalid payment date.");
        if(paymentMethod==null||paymentMethod.trim().isEmpty()) throw new ValidationException("Payment method is required.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return paymentId+" | "+paymentReference+" | "+amount+" | "+paymentMethod+" | "+paymentDate;}
}
