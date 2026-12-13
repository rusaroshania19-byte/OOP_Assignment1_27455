package com.auca.taxtype;
import com.auca.interfaces.Identifiable;
import com.auca.interfaces.Validatable;
import com.auca.exceptions.ValidationException;
import java.math.BigDecimal;
public class TaxType implements Identifiable, Validatable {
    private String taxTypeId;
    private String taxCode;
    private String taxName;
    private BigDecimal rate;
    private String filingFrequency;
    private boolean active;
    public TaxType(String taxTypeId, String taxCode, String taxName, BigDecimal rate, String filingFrequency, boolean active) {
        this.taxTypeId=taxTypeId; this.taxCode=taxCode; this.taxName=taxName; this.rate=rate; this.filingFrequency=filingFrequency; this.active=active;
    }
    public String getTaxTypeId(){return taxTypeId;} public String getTaxCode(){return taxCode;} public String getTaxName(){return taxName;}
    public BigDecimal getRate(){return rate;} public String getFilingFrequency(){return filingFrequency;}
    public void setTaxTypeId(String x){taxTypeId=x;} public void setTaxCode(String x){taxCode=x;} public void setTaxName(String x){taxName=x;}
    public void setRate(BigDecimal x){rate=x;} public void setFilingFrequency(String x){filingFrequency=x;} public void setActive(boolean x){active=x;}
    public String getId(){return taxTypeId;} public String getDisplayName(){return taxCode+" - "+taxName;} public boolean isActive(){return active;}
    public void validate() throws ValidationException {
        if(taxTypeId==null||taxTypeId.trim().isEmpty()) throw new ValidationException("Tax type ID is required.");
        if(taxCode==null||taxCode.trim().isEmpty()) throw new ValidationException("Tax code is required.");
        if(taxName==null||taxName.trim().isEmpty()) throw new ValidationException("Tax name is required.");
        if(rate==null||rate.signum()<0||rate.compareTo(new BigDecimal("100"))>0) throw new ValidationException("Rate must be from 0 to 100.");
        if(!"MONTHLY".equals(filingFrequency)&&!"QUARTERLY".equals(filingFrequency)&&!"ANNUAL".equals(filingFrequency)) throw new ValidationException("Invalid filing frequency.");
    }
    public void printDetails(){System.out.println(getSummary());}
    public String getSummary(){return getDisplayName()+" ("+filingFrequency+", "+rate+"%)";}
}
