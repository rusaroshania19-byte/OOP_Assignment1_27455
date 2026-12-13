package com.auca.penalty;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import com.auca.taxobligation.TaxObligation;
import java.math.BigDecimal;
public class Penalty implements Identifiable, Validatable {
    private String penaltyId;
    private TaxObligation obligation;
    private String penaltyType;
    private BigDecimal baseAmount;
    private BigDecimal penaltyRate;
    private BigDecimal penaltyAmount;
    public Penalty(String penaltyId,TaxObligation obligation,String penaltyType,BigDecimal baseAmount,BigDecimal penaltyRate,BigDecimal penaltyAmount){this.penaltyId=penaltyId;this.obligation=obligation;this.penaltyType=penaltyType;this.baseAmount=baseAmount;this.penaltyRate=penaltyRate;this.penaltyAmount=penaltyAmount;}
    public String getPenaltyId(){return penaltyId;} public TaxObligation getObligation(){return obligation;} public String getPenaltyType(){return penaltyType;} public BigDecimal getBaseAmount(){return baseAmount;} public BigDecimal getPenaltyRate(){return penaltyRate;} public BigDecimal getPenaltyAmount(){return penaltyAmount;}
    public void setPenaltyId(String x){penaltyId=x;} public void setObligation(TaxObligation x){obligation=x;} public void setPenaltyType(String x){penaltyType=x;} public void setBaseAmount(BigDecimal x){baseAmount=x;} public void setPenaltyRate(BigDecimal x){penaltyRate=x;} public void setPenaltyAmount(BigDecimal x){penaltyAmount=x;}
    public String getId(){return penaltyId;} public String getDisplayName(){return penaltyId+" "+penaltyType;} public boolean isActive(){return true;}
    public void validate() throws ValidationException {
        if(penaltyId==null||penaltyId.trim().isEmpty()) throw new ValidationException("Penalty ID is required.");
        if(obligation==null) throw new ValidationException("Obligation is required.");
        if(penaltyType==null||penaltyType.trim().isEmpty()) throw new ValidationException("Penalty type is required.");
        if(baseAmount==null||baseAmount.signum()<0||penaltyRate==null||penaltyRate.signum()<0||penaltyAmount==null||penaltyAmount.signum()<0) throw new ValidationException("Penalty amounts and rate cannot be negative.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return penaltyId+" | "+obligation.getObligationId()+" | "+penaltyType+" | "+penaltyAmount;}
}
