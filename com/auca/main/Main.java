package com.auca.main;

import com.auca.abstracts.RegisteredTaxpayer;
import com.auca.abstracts.TaxParty;
import com.auca.interfaces.Identifiable;
import com.auca.exceptions.*;
import com.auca.individualtaxpayer.IndividualTaxpayer;
import com.auca.corporatetaxpayer.CorporateTaxpayer;
import com.auca.revenueofficer.RevenueOfficer;
import com.auca.taxtype.TaxType;
import com.auca.taxobligation.TaxObligation;
import com.auca.taxdeclaration.TaxDeclaration;
import com.auca.taxassessment.TaxAssessment;
import com.auca.taxpayment.TaxPayment;
import com.auca.penalty.Penalty;
import com.auca.taxrefund.TaxRefund;
import com.auca.taxclearance.TaxClearance;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.Scanner;

public class Main {
    private static final Scanner scanner = new Scanner(System.in);
    private static IndividualTaxpayer[] individuals = new IndividualTaxpayer[100];
    private static CorporateTaxpayer[] corporations = new CorporateTaxpayer[100];
    private static RevenueOfficer[] officers = new RevenueOfficer[100];
    private static TaxType[] taxTypes = new TaxType[100];
    private static TaxObligation[] obligations = new TaxObligation[300];
    private static TaxDeclaration[] declarations = new TaxDeclaration[300];
    private static TaxAssessment[] assessments = new TaxAssessment[300];
    private static TaxPayment[] payments = new TaxPayment[300];
    private static Penalty[] penalties = new Penalty[300];
    private static TaxRefund[] refunds = new TaxRefund[300];
    private static TaxClearance[] clearances = new TaxClearance[300];
    private static int individualCount, corporateCount, officerCount, taxTypeCount, obligationCount, declarationCount, assessmentCount, paymentCount, penaltyCount, refundCount, clearanceCount;

    public static void main(String[] args) {
        while (true) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": registerIndividual(); break;
                    case "2": registerCorporate(); break;
                    case "3": registerOfficer(); break;
                    case "4": registerTaxType(); break;
                    case "5": createObligation(); break;
                    case "6": fileDeclaration(); break;
                    case "7": assessDeclaration(); break;
                    case "8": confirmAssessment(); break;
                    case "9": viewAll(); break;
                    case "10": viewDeclarationHistory(); break;
                    case "11": viewAssessmentHistory(); break;
                    case "12": recordPayment(); break;
                    case "13": recordPenalty(); break;
                    case "14": refundWorkflow(); break;
                    case "15": clearanceWorkflow(); break;
                    case "16": searchRecord(); break;
                    case "17": updateRecord(); break;
                    case "18": taxpayerStatement(); break;
                    case "19": outstandingBalances(); break;
                    case "20": taxReports(); break;
                    case "21": demonstratePolymorphism(); break;
                    case "0": System.out.println("Goodbye."); return;
                    default: throw new ValidationException("Unknown menu option.");
                }
            } catch (Exception ex) {
                if (ex instanceof DuplicateRecordException || ex instanceof RecordNotFoundException || ex instanceof PrerequisiteMissingException ||
                    ex instanceof InvalidTaxPeriodException || ex instanceof InvalidTaxCalculationException || ex instanceof OverpaymentException ||
                    ex instanceof UnauthorizedApprovalException || ex instanceof InvalidStatusTransitionException || ex instanceof ValidationException) {
                    System.out.println("Error: " + ex.getMessage());
                } else {
                    System.out.println("Error: " + ex.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("================ TAX ADMINISTRATION MANAGEMENT ================");
        System.out.println(" 1 Register Individual Taxpayer     12 Record Tax Payment");
        System.out.println(" 2 Register Corporate Taxpayer      13 Calculate / Record Penalty");
        System.out.println(" 3 Register Revenue Officer        14 Request / Approve Refund");
        System.out.println(" 4 Register Tax Type               15 Request / Issue Tax Clearance");
        System.out.println(" 5 Create Tax Obligation           16 Search Record by ID / TIN");
        System.out.println(" 6 File Tax Declaration            17 Update Eligible Record");
        System.out.println(" 7 Assess Declaration              18 View Taxpayer Statement");
        System.out.println(" 8 Confirm Assessment             19 View Outstanding Balances");
        System.out.println(" 9 View All Records                20 View Tax Reports");
        System.out.println("10 View Declaration History        21 Demonstrate Polymorphism");
        System.out.println("11 View Assessment History          0 Exit");
        System.out.print("Select option: ");
    }

    private static String line(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String requiredText(String label, int min, int max) throws ValidationException {
        while (true) {
            String value = line(label);
            if (value.length() >= min && value.length() <= max) return value;
            System.out.println("Error: value must be " + min + "-" + max + " characters.");
        }
    }

    private static String dateText(String label) throws ValidationException {
        while (true) {
            String value = line(label);
            try {
                LocalDate.parse(value);
                return value;
            } catch (DateTimeParseException ex) {
                System.out.println("Error: invalid date. Use YYYY-MM-DD.");
            }
        }
    }

    private static LocalDate date(String label) throws ValidationException {
        while (true) {
            try {
                return LocalDate.parse(dateText(label));
            } catch (DateTimeParseException ex) {
                System.out.println("Error: invalid date.");
            }
        }
    }

    private static BigDecimal money(String label) throws ValidationException {
        while (true) {
            String value = line(label);
            try {
                BigDecimal amount = new BigDecimal(value);
                if (amount.scale() > 2) throw new ValidationException("Amount must have at most 2 decimal places.");
                if (amount.signum() < 0) throw new ValidationException("Amount cannot be negative.");
                if (amount.compareTo(new BigDecimal("999999999999.99")) > 0) throw new ValidationException("Amount exceeds maximum.");
                return amount.setScale(2, RoundingMode.HALF_UP);
            } catch (NumberFormatException ex) {
                System.out.println("Error: invalid numeric value.");
            } catch (ValidationException ex) {
                System.out.println("Error: " + ex.getMessage());
            }
        }
    }

    private static boolean yesNo(String label) throws ValidationException {
        while (true) {
            String value = line(label).toUpperCase();
            if ("YES".equals(value) || "Y".equals(value)) return true;
            if ("NO".equals(value) || "N".equals(value)) return false;
            System.out.println("Error: enter YES or NO.");
        }
    }

    private static void fourStepReview(String title, String[] fields) {
        System.out.println("+------------------ " + title + " ------------------+");
        for (int i = 0; i < fields.length; i++) System.out.println(String.format("%02d", i + 1) + " " + fields[i]);
        System.out.println("NEXT / BACK / CANCEL");
        System.out.println("+-------------------------------------------------+");
    }

    private static boolean reviewSave(String title, String[] lines) {
        System.out.println("+------------------ " + title + " ------------------+");
        for (int i = 0; i < lines.length; i++) System.out.println(String.format("%02d", i + 1) + " " + lines[i]);
        System.out.println("[1] SAVE  [2] EDIT FIELD  [0] CANCEL");
        while (true) {
            String choice = line("Choice: ");
            if ("1".equals(choice)) return true;
            if ("0".equals(choice)) return false;
            if ("2".equals(choice)) return false;
            System.out.println("Invalid choice.");
        }
    }

    private static boolean partyValid(String partyId, String first, String last, String email, String phone, LocalDate birth) throws ValidationException {
        if (partyId == null || partyId.length() < 4 || partyId.length() > 30) throw new ValidationException("Party ID must be 4-30 characters.");
        if (first.length() < 2 || first.length() > 60 || last.length() < 2 || last.length() > 60) throw new ValidationException("Names must be 2-60 characters.");
        if (email.length() > 120 || !email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) throw new ValidationException("Invalid email.");
        if (!phone.matches("\\+?[0-9]{10,15}")) throw new ValidationException("Phone must contain 10-15 digits with optional leading +.");
        if (birth == null || !birth.isBefore(LocalDate.now())) throw new ValidationException("Birth date must be in the past.");
        return true;
    }

    private static boolean uniquePartyId(String id) {
        for (int i = 0; i < individualCount; i++) if (individuals[i].getPartyId().equals(id)) return false;
        for (int i = 0; i < corporateCount; i++) if (corporations[i].getPartyId().equals(id)) return false;
        for (int i = 0; i < officerCount; i++) if (officers[i].getPartyId().equals(id)) return false;
        return true;
    }

    private static boolean uniqueTin(String tin) {
        for (int i = 0; i < individualCount; i++) if (individuals[i].getTin().equals(tin)) return false;
        for (int i = 0; i < corporateCount; i++) if (corporations[i].getTin().equals(tin)) return false;
        return true;
    }

    private static RegisteredTaxpayer findTaxpayerByTin(String tin) throws RecordNotFoundException {
        for (int i = 0; i < individualCount; i++) if (individuals[i].getTin().equals(tin)) return individuals[i];
        for (int i = 0; i < corporateCount; i++) if (corporations[i].getTin().equals(tin)) return corporations[i];
        throw new RecordNotFoundException("Taxpayer not found.");
    }

    private static void registerIndividual() throws Exception {
        if (individualCount >= individuals.length) throw new DuplicateRecordException("Individual taxpayer capacity reached.");
        System.out.println("STEP 1 OF 4 - PERSONAL DETAILS");
        String partyId;
        while (true) {
            partyId = requiredText("01 Party ID [String, unique, 4-30]: ", 4, 30);
            if (uniquePartyId(partyId)) break;
            throw new DuplicateRecordException("Duplicate party ID.");
        }
        String first = requiredText("02 First name [String, 2-60]: ", 2, 60);
        String last = requiredText("03 Last name [String, 2-60]: ", 2, 60);
        String email;
        while (true) { email=line("04 Email [valid email]: "); if(email.length()<=120&&email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))break; System.out.println("Error: invalid email."); }
        String phone;
        while (true) { phone=line("05 Phone [10-15 digits, optional +]: "); if(phone.matches("\\+?[0-9]{10,15}"))break; System.out.println("Error: invalid phone."); }
        LocalDate birth=date("06 Date of birth [YYYY-MM-DD]: ");
        partyValid(partyId, first, last, email, phone, birth);

        System.out.println("STEP 2 OF 4 - REGISTERED TAXPAYER");
        String tin;
        while (true) { tin=line("TIN [String, exactly 9 digits]: "); if(tin.matches("\\d{9}")&&uniqueTin(tin))break; if(!tin.matches("\\d{9}"))System.out.println("Error: TIN must be exactly 9 digits."); else throw new DuplicateRecordException("Duplicate TIN."); }
        LocalDate registration=date("Registration date [YYYY-MM-DD]: ");
        if (!birth.isBefore(registration)) throw new ValidationException("Birth date must precede registration.");
        String status;
        while (true) { status=line("Status [ACTIVE/SUSPENDED/CLOSED]: ").toUpperCase(); if(status.equals("ACTIVE")||status.equals("SUSPENDED")||status.equals("CLOSED"))break; System.out.println("Error: invalid taxpayer status."); }
        String district=requiredText("District [String, 2-60]: ",2,60);
        String sector=requiredText("Sector [String, 2-60]: ",2,60);
        String taxOffice=requiredText("Tax office [String, 2-60]: ",2,60);

        System.out.println("STEP 3 OF 4 - INDIVIDUAL DETAILS");
        String nationalId;
        while (true) { nationalId=line("National ID [exactly 16 digits]: "); if(nationalId.matches("\\d{16}")&&uniqueNationalId(nationalId))break; if(!nationalId.matches("\\d{16}"))System.out.println("Error: National ID must be 16 digits."); else throw new DuplicateRecordException("Duplicate national ID."); }
        String occupation=requiredText("Occupation [String, 2-60]: ",2,60);
        String businessName=requiredText("Business name [String, 2-60]: ",2,60);
        LocalDate businessStart=date("Business start date [YYYY-MM-DD]: ");
        if (!businessStart.isBefore(registration)) throw new ValidationException("Business start date must precede registration.");
        BigDecimal turnover=money("Annual turnover [BigDecimal, 2 decimals]: ");
        boolean resident=yesNo("Resident [YES/NO]: ");

        IndividualTaxpayer taxpayer=new IndividualTaxpayer(partyId,first,last,email,phone,birth,tin,registration,status,district,sector,taxOffice,nationalId,occupation,businessName,businessStart,turnover,resident);
        taxpayer.validate();
        String[] review={partyId,first,last,email,phone,birth.toString(),tin,registration.toString(),status,district,sector,taxOffice,nationalId,occupation,businessName,businessStart.toString(),turnover.toPlainString(),resident?"YES":"NO"};
        if (!reviewSave("REVIEW INDIVIDUAL TAXPAYER",review)) throw new InvalidStatusTransitionException("Operation cancelled.");
        individuals[individualCount++]=taxpayer;
        System.out.println("Individual taxpayer saved.");
    }

    private static boolean uniqueNationalId(String id) {
        for (int i=0;i<individualCount;i++) if(individuals[i].getNationalId().equals(id)) return false;
        return true;
    }

    private static void registerCorporate() throws Exception {
        if(corporateCount>=corporations.length) throw new DuplicateRecordException("Corporate taxpayer capacity reached.");
        System.out.println("STEP 1 OF 4 - PERSONAL DETAILS");
        String partyId;
        while(true){partyId=requiredText("01 Party ID [String, unique, 4-30]: ",4,30);if(uniquePartyId(partyId))break;throw new DuplicateRecordException("Duplicate party ID.");}
        String first=requiredText("02 First name [String, 2-60]: ",2,60);
        String last=requiredText("03 Last name [String, 2-60]: ",2,60);
        String email;
        while(true){email=line("04 Email [valid email]: ");if(email.length()<=120&&email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))break;System.out.println("Error: invalid email.");}
        String phone;
        while(true){phone=line("05 Phone [10-15 digits]: ");if(phone.matches("\\+?[0-9]{10,15}"))break;System.out.println("Error: invalid phone.");}
        LocalDate birth=date("06 Date of birth [YYYY-MM-DD]: ");
        partyValid(partyId,first,last,email,phone,birth);
        System.out.println("STEP 2 OF 4 - REGISTERED TAXPAYER");
        String tin;
        while(true){tin=line("TIN [exactly 9 digits]: ");if(tin.matches("\\d{9}")&&uniqueTin(tin))break;if(!tin.matches("\\d{9}"))System.out.println("Error: TIN must be 9 digits.");else throw new DuplicateRecordException("Duplicate TIN.");}
        LocalDate registration=date("Registration date [YYYY-MM-DD]: ");
        if(!birth.isBefore(registration))throw new ValidationException("Birth date must precede registration.");
        String status;
        while(true){status=line("Status [ACTIVE/SUSPENDED/CLOSED]: ").toUpperCase();if(status.equals("ACTIVE")||status.equals("SUSPENDED")||status.equals("CLOSED"))break;System.out.println("Error: invalid status.");}
        String district=requiredText("District [String, 2-60]: ",2,60);
        String sector=requiredText("Sector [String, 2-60]: ",2,60);
        String taxOffice=requiredText("Tax office [String, 2-60]: ",2,60);
        System.out.println("STEP 3 OF 4 - CORPORATE DETAILS");
        String regNo;
        while(true){regNo=line("Company registration [5-30 uppercase letters/digits/hyphens]: ").toUpperCase();if(regNo.matches("[A-Z0-9-]{5,30}")&&uniqueRegistration(regNo))break;if(!regNo.matches("[A-Z0-9-]{5,30}"))System.out.println("Error: invalid registration format.");else throw new DuplicateRecordException("Duplicate company registration.");}
        String legalName=requiredText("Legal name [String, 3-120]: ",3,120);
        LocalDate incorporation=date("Incorporation date [YYYY-MM-DD]: ");
        if(!incorporation.isBefore(registration))throw new ValidationException("Incorporation date must precede registration.");
        String businessSector=requiredText("Business sector [String, 2-60]: ",2,60);
        String representative=requiredText("Authorized representative [String, 2-60]: ",2,60);
        BigDecimal turnover=money("Annual turnover [BigDecimal, 2 decimals]: ");
        CorporateTaxpayer taxpayer=new CorporateTaxpayer(partyId,first,last,email,phone,birth,tin,registration,status,district,sector,taxOffice,regNo,legalName,incorporation,businessSector,representative,turnover);
        taxpayer.validate();
        String[] review={partyId,first,last,email,phone,birth.toString(),tin,registration.toString(),status,district,sector,taxOffice,regNo,legalName,incorporation.toString(),businessSector,representative,turnover.toPlainString()};
        if(!reviewSave("REVIEW CORPORATE TAXPAYER",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        corporations[corporateCount++]=taxpayer;
        System.out.println("Corporate taxpayer saved.");
    }

    private static boolean uniqueRegistration(String reg){
        for(int i=0;i<corporateCount;i++)if(corporations[i].getCompanyRegistrationNo().equals(reg))return false;
        return true;
    }

    private static void registerOfficer() throws Exception{
        if(officerCount>=officers.length)throw new DuplicateRecordException("Officer capacity reached.");
        System.out.println("STEP 1 OF 4 - PERSONAL DETAILS");
        String partyId;
        while(true){partyId=requiredText("01 Party ID [String, 4-30]: ",4,30);if(uniquePartyId(partyId))break;throw new DuplicateRecordException("Duplicate party ID.");}
        String first=requiredText("02 First name [String, 2-60]: ",2,60);
        String last=requiredText("03 Last name [String, 2-60]: ",2,60);
        String email;
        while(true){email=line("04 Email [valid email]: ");if(email.matches("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"))break;System.out.println("Error: invalid email.");}
        String phone;
        while(true){phone=line("05 Phone [10-15 digits]: ");if(phone.matches("\\+?[0-9]{10,15}"))break;System.out.println("Error: invalid phone.");}
        LocalDate birth=date("06 Date of birth [YYYY-MM-DD]: ");
        partyValid(partyId,first,last,email,phone,birth);
        System.out.println("STEP 2 OF 4 - OFFICER DETAILS");
        String staff;
        while(true){staff=line("Staff number [String, unique]: ");if(uniqueStaff(staff))break;throw new DuplicateRecordException("Duplicate staff number.");}
        String department=requiredText("Department [String, 2-60]: ",2,60);
        String role=requiredText("Role [String, 2-60]: ",2,60);
        LocalDate hire=date("Hire date [YYYY-MM-DD]: ");
        if(hire.isAfter(LocalDate.now()))throw new ValidationException("Hire date cannot be future.");
        BigDecimal limit=money("Approval limit [BigDecimal, 2 decimals]: ");
        boolean active=yesNo("Active [YES/NO]: ");
        RevenueOfficer officer=new RevenueOfficer(partyId,first,last,email,phone,birth,staff,department,role,hire,limit,active);
        officer.validate();
        String[] review={partyId,first,last,email,phone,birth.toString(),staff,department,role,hire.toString(),limit.toPlainString(),active?"YES":"NO"};
        if(!reviewSave("REVIEW REVENUE OFFICER",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        officers[officerCount++]=officer;
        System.out.println("Revenue officer saved.");
    }

    private static boolean uniqueStaff(String staff){
        for(int i=0;i<officerCount;i++)if(officers[i].getStaffNumber().equals(staff))return false;
        return true;
    }

    private static void registerTaxType()throws Exception{
        if(taxTypeCount>=taxTypes.length)throw new DuplicateRecordException("Tax type capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION");
        String id=requiredText("Tax type ID [String, 4-30]: ",4,30);
        String code;
        while(true){code=line("Tax code [String, unique]: ").toUpperCase();if(uniqueTaxCode(code))break;throw new DuplicateRecordException("Duplicate tax code.");}
        System.out.println("STEP 2 OF 4 - TAX DETAILS");
        String name=requiredText("Tax name [String, 2-60]: ",2,60);
        BigDecimal rate=money("Tax rate [0-100, percent]: ");
        if(rate.compareTo(new BigDecimal("100"))>0)throw new ValidationException("Tax rate cannot exceed 100.");
        String frequency;
        while(true){frequency=line("Filing frequency [MONTHLY/QUARTERLY/ANNUAL]: ").toUpperCase();if(frequency.equals("MONTHLY")||frequency.equals("QUARTERLY")||frequency.equals("ANNUAL"))break;System.out.println("Error: invalid filing frequency.");}
        boolean active=yesNo("Active [YES/NO]: ");
        TaxType tax=new TaxType(id,code,name,rate,frequency,active);
        tax.validate();
        String[]review={id,code,name,rate.toPlainString(),frequency,active?"YES":"NO"};
        if(!reviewSave("REVIEW TAX TYPE",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        taxTypes[taxTypeCount++]=tax;
        System.out.println("Tax type saved.");
    }

    private static boolean uniqueTaxCode(String code){for(int i=0;i<taxTypeCount;i++)if(taxTypes[i].getTaxCode().equals(code))return false;return true;}
 
    private static RegisteredTaxpayer selectTaxpayer()throws Exception{
        if(individualCount+corporateCount==0)throw new PrerequisiteMissingException("No taxpayer exists.");
        String tin=line("Taxpayer TIN [9 digits]: ");
        RegisteredTaxpayer taxpayer=findTaxpayerByTin(tin);
        if(!taxpayer.isActive())throw new ValidationException("Taxpayer must be active.");
        return taxpayer;
    }

    private static TaxType selectTaxType()throws Exception{
        if(taxTypeCount==0)throw new PrerequisiteMissingException("No tax type exists.");
        String code=line("Tax code: ").toUpperCase();
        for(int i=0;i<taxTypeCount;i++)if(taxTypes[i].getTaxCode().equals(code)){if(!taxTypes[i].isActive())throw new ValidationException("Tax type must be active.");return taxTypes[i];}
        throw new RecordNotFoundException("Tax type not found.");
    }

    private static TaxObligation selectObligation()throws Exception{
        if(obligationCount==0)throw new PrerequisiteMissingException("No obligation exists.");
        String id=line("Obligation ID: ");
        for(int i=0;i<obligationCount;i++)if(obligations[i].getObligationId().equals(id))return obligations[i];
        throw new RecordNotFoundException("Obligation not found.");
    }

    private static TaxDeclaration selectDeclaration()throws Exception{
        if(declarationCount==0)throw new PrerequisiteMissingException("No declaration exists.");
        String id=line("Declaration ID: ");
        for(int i=0;i<declarationCount;i++)if(declarations[i].getDeclarationId().equals(id))return declarations[i];
        throw new RecordNotFoundException("Declaration not found.");
    }

    private static TaxAssessment selectAssessment()throws Exception{
        if(assessmentCount==0)throw new PrerequisiteMissingException("No assessment exists.");
        String id=line("Assessment ID: ");
        for(int i=0;i<assessmentCount;i++)if(assessments[i].getAssessmentId().equals(id))return assessments[i];
        throw new RecordNotFoundException("Assessment not found.");
    }

    private static void createObligation()throws Exception{
        if(obligationCount>=obligations.length)throw new DuplicateRecordException("Obligation capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Obligation ID [String, unique]: ");
        for(int i=0;i<obligationCount;i++)if(obligations[i].getObligationId().equals(id))throw new DuplicateRecordException("Duplicate obligation ID.");
        System.out.println("STEP 2 OF 4 - ENTITIES");
        RegisteredTaxpayer taxpayer=selectTaxpayer();
        TaxType taxType=selectTaxType();
        System.out.println("STEP 3 OF 4 - PERIOD");
        LocalDate start=date("Period start [YYYY-MM-DD]: ");
        LocalDate end=date("Period end [YYYY-MM-DD]: ");
        LocalDate due=date("Due date [YYYY-MM-DD]: ");
        TaxObligation obligation=new TaxObligation(id,taxpayer,taxType,start,end,due);
        obligation.validate();
        for(int i=0;i<obligationCount;i++){
            TaxObligation old=obligations[i];
            if(old.getTaxpayer()==taxpayer&&old.getTaxType()==taxType&&start.compareTo(old.getPeriodEnd())<=0&&end.compareTo(old.getPeriodStart())>=0)
                throw new InvalidTaxPeriodException("Overlapping obligation for the same taxpayer and tax type.");
        }
        String[]review={id,taxpayer.getTin(),taxType.getTaxCode(),start.toString(),end.toString(),due.toString()};
        if(!reviewSave("REVIEW TAX OBLIGATION",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        obligations[obligationCount++]=obligation;
        System.out.println("Tax obligation saved.");
    }

    private static void fileDeclaration()throws Exception{
        if(declarationCount>=declarations.length)throw new DuplicateRecordException("Declaration capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Declaration ID [String, unique]: ");
        for(int i=0;i<declarationCount;i++)if(declarations[i].getDeclarationId().equals(id))throw new DuplicateRecordException("Duplicate declaration ID.");
        System.out.println("STEP 2 OF 4 - OBLIGATION");
        TaxObligation obligation=selectObligation();
        for(int i=0;i<declarationCount;i++)if(declarations[i].getObligation()==obligation&&declarations[i].isActive())throw new DuplicateRecordException("One active declaration already exists for this obligation.");
        System.out.println("STEP 3 OF 4 - CALCULATION");
        LocalDate filing=date("Filing date [YYYY-MM-DD]: ");
        if(filing.isAfter(LocalDate.now()))throw new ValidationException("Future filing date is not allowed.");
        BigDecimal taxable=money("Taxable amount [BigDecimal, 2 decimals]: ");
        BigDecimal declared=money("Declared tax [BigDecimal, 2 decimals]: ");
        BigDecimal expected=taxable.multiply(obligation.getTaxType().getRate()).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP);
        if(declared.subtract(expected).abs().compareTo(new BigDecimal("0.01"))>0)throw new InvalidTaxCalculationException("Declared tax does not match expected tax "+expected+".");
        String status=filing.isAfter(obligation.getDueDate())?"LATE":"FILED";
        TaxDeclaration declaration=new TaxDeclaration(id,obligation,filing,taxable,declared,status);
        declaration.validate();
        String[]review={id,obligation.getObligationId(),filing.toString(),taxable.toPlainString(),declared.toPlainString(),status};
        if(!reviewSave("REVIEW TAX DECLARATION",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        declarations[declarationCount++]=declaration;
        System.out.println("Tax declaration saved.");
    }

    private static void assessDeclaration()throws Exception{
        if(assessmentCount>=assessments.length)throw new DuplicateRecordException("Assessment capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Assessment ID [String, unique]: ");
        for(int i=0;i<assessmentCount;i++)if(assessments[i].getAssessmentId().equals(id))throw new DuplicateRecordException("Duplicate assessment ID.");
        System.out.println("STEP 2 OF 4 - DECLARATION");
        TaxDeclaration declaration=selectDeclaration();
        if("REJECTED".equals(declaration.getStatus()))throw new InvalidStatusTransitionException("Rejected declaration cannot be assessed.");
        System.out.println("STEP 3 OF 4 - ASSESSMENT");
        BigDecimal assessed=money("Assessed tax [BigDecimal, 2 decimals]: ");
        BigDecimal adjustment=money("Adjustment amount [BigDecimal, 2 decimals]: ");
        LocalDate date=date("Assessment date [YYYY-MM-DD]: ");
        if(date.isAfter(LocalDate.now()))throw new ValidationException("Future assessment date is not allowed.");
        String status="DRAFT";
        TaxAssessment assessment=new TaxAssessment(id,declaration,assessed,adjustment,date,status);
        assessment.validate();
        String[]review={id,declaration.getDeclarationId(),assessed.toPlainString(),adjustment.toPlainString(),date.toString(),status};
        if(!reviewSave("REVIEW TAX ASSESSMENT",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        assessments[assessmentCount++]=assessment;
        declaration.setStatus("ASSESSED");
        System.out.println("Tax assessment saved.");
    }

    private static void confirmAssessment()throws Exception{
        TaxAssessment assessment=selectAssessment();
        if(!"DRAFT".equals(assessment.getStatus()))throw new InvalidStatusTransitionException("Only DRAFT assessments can be confirmed.");
        String choice=line("Confirm assessment [YES/NO]: ").toUpperCase();
        if(!choice.equals("YES")&&!choice.equals("Y"))throw new InvalidStatusTransitionException("Operation cancelled.");
        assessment.setStatus("CONFIRMED");
        System.out.println("Assessment confirmed.");
    }

    private static BigDecimal penaltyTotal(TaxObligation obligation){
        BigDecimal total=BigDecimal.ZERO;
        for(int i=0;i<penaltyCount;i++)if(penalties[i].getObligation()==obligation)total=total.add(penalties[i].getPenaltyAmount());
        return total;
    }

    private static BigDecimal confirmedPayments(TaxAssessment assessment){
        BigDecimal total=BigDecimal.ZERO;
        for(int i=0;i<paymentCount;i++)if(payments[i].getAssessment()==assessment)total=total.add(payments[i].getAmount());
        return total;
    }

    private static BigDecimal balance(TaxAssessment assessment){
        TaxObligation obligation=assessment.getDeclaration().getObligation();
        return assessment.getTotal().add(penaltyTotal(obligation)).subtract(confirmedPayments(assessment)).max(BigDecimal.ZERO);
    }

    private static void recordPayment()throws Exception{
        if(paymentCount>=payments.length)throw new DuplicateRecordException("Payment capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Payment ID [String, unique]: ");
        for(int i=0;i<paymentCount;i++)if(payments[i].getPaymentId().equals(id))throw new DuplicateRecordException("Duplicate payment ID.");
        System.out.println("STEP 2 OF 4 - ASSESSMENT");
        TaxAssessment assessment=selectAssessment();
        if(!"CONFIRMED".equals(assessment.getStatus()))throw new ValidationException("Payment requires a CONFIRMED assessment.");
        System.out.println("STEP 3 OF 4 - PAYMENT");
        String reference;
        while(true){reference=line("Payment reference [unique]: ");if(uniquePaymentReference(reference))break;throw new DuplicateRecordException("Duplicate payment reference.");}
        BigDecimal amount=money("Payment amount [>0]: ");
        if(amount.signum()<=0)throw new ValidationException("Payment amount must be greater than zero.");
        LocalDate date=date("Payment date [YYYY-MM-DD]: ");
        if(date.isAfter(LocalDate.now()))throw new ValidationException("Future payment date is not allowed.");
        String method=requiredText("Payment method [String, 2-60]: ",2,60);
        BigDecimal balance=balance(assessment);
        if(amount.compareTo(balance)>0)throw new OverpaymentException("Payment amount exceeds outstanding balance "+balance+".");
        TaxPayment payment=new TaxPayment(id,assessment,reference,amount,date,method);
        payment.validate();
        String[]review={id,assessment.getAssessmentId(),reference,amount.toPlainString(),date.toString(),method};
        if(!reviewSave("REVIEW TAX PAYMENT",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        payments[paymentCount++]=payment;
        System.out.println("Tax payment saved.");
    }

    private static boolean uniquePaymentReference(String reference){
        for(int i=0;i<paymentCount;i++)if(payments[i].getPaymentReference().equals(reference))return false;
        return true;
    }

    private static void recordPenalty()throws Exception{
        if(penaltyCount>=penalties.length)throw new DuplicateRecordException("Penalty capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Penalty ID [String, unique]: ");
        System.out.println("STEP 2 OF 4 - OBLIGATION");
        TaxObligation obligation=selectObligation();
        String type;
        while(true){type=line("Penalty type [LATE_FILING]: ").toUpperCase();if(type.equals("LATE_FILING"))break;System.out.println("Error: only LATE_FILING is allowed.");}
        for(int i=0;i<penaltyCount;i++)if(penalties[i].getObligation()==obligation&&penalties[i].getPenaltyType().equals(type))throw new DuplicateRecordException("Penalty is unique by obligation and type.");
        boolean late=false;
        for(int i=0;i<declarationCount;i++)if(declarations[i].getObligation()==obligation&&"LATE".equals(declarations[i].getStatus()))late=true;
        if(!late)throw new ValidationException("Late-filing penalty requires a late declaration.");
        System.out.println("STEP 3 OF 4 - CALCULATION");
        BigDecimal base=money("Base amount [BigDecimal, 2 decimals]: ");
        BigDecimal rate=new BigDecimal("5");
        BigDecimal amount=base.multiply(rate).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP);
        Penalty penalty=new Penalty(id,obligation,type,base,rate,amount);
        penalty.validate();
        String[]review={id,obligation.getObligationId(),type,base.toPlainString(),rate.toPlainString(),amount.toPlainString()};
        if(!reviewSave("REVIEW PENALTY",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        penalties[penaltyCount++]=penalty;
        System.out.println("Penalty saved.");
    }

    private static void refundWorkflow()throws Exception{
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String refundId=line("Refund ID [String, unique]: ");
        for(int i=0;i<refundCount;i++)if(refunds[i].getRefundId().equals(refundId))throw new DuplicateRecordException("Duplicate refund ID.");
        System.out.println("STEP 2 OF 4 - ASSESSMENT");
        RegisteredTaxpayer taxpayer=selectTaxpayer();
        TaxAssessment assessment=selectAssessment();
        if(assessment.getDeclaration().getObligation().getTaxpayer()!=taxpayer)throw new ValidationException("Assessment must belong to selected taxpayer.");
        for(int i=0;i<refundCount;i++)if(refunds[i].getAssessment()==assessment&&"PENDING".equals(refunds[i].getStatus()))throw new DuplicateRecordException("Pending refund already exists for this assessment.");
        BigDecimal payments=confirmedPayments(assessment);
        BigDecimal overpayment=payments.subtract(assessment.getTotal().add(penaltyTotal(assessment.getDeclaration().getObligation())));
        if(overpayment.signum()<0)overpayment=BigDecimal.ZERO;
        if(overpayment.signum()<=0)throw new OverpaymentException("Verified overpayment is required.");
        System.out.println("STEP 3 OF 4 - REFUND");
        BigDecimal requested=money("Requested refund amount [cannot exceed "+overpayment.toPlainString()+"]: ");
        if(requested.compareTo(overpayment)>0)throw new OverpaymentException("Refund cannot exceed overpayment.");
        LocalDate date=date("Request date [YYYY-MM-DD]: ");
        if(date.isAfter(LocalDate.now()))throw new ValidationException("Future refund request date is not allowed.");
        String status="PENDING";
        TaxRefund refund=new TaxRefund(refundId,taxpayer,assessment,requested,date,status);
        refund.validate();
        String[]review={refundId,taxpayer.getTin(),assessment.getAssessmentId(),requested.toPlainString(),date.toString(),status};
        if(!reviewSave("REVIEW REFUND REQUEST",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        refunds[refundCount++]=refund;
        System.out.println("Refund request saved.");

        String approve=line("Approve now [YES/NO]: ").toUpperCase();
        if(approve.equals("YES")||approve.equals("Y")){
            if(officerCount==0)throw new PrerequisiteMissingException("No revenue officer exists.");
            String staff=line("Approving officer staff number: ");
            RevenueOfficer officer=null;
            for(int i=0;i<officerCount;i++)if(officers[i].getStaffNumber().equals(staff)){officer=officers[i];break;}
            if(officer==null)throw new RecordNotFoundException("Revenue officer not found.");
            if(!officer.isActive())throw new UnauthorizedApprovalException("Approving officer is inactive.");
            if(requested.compareTo(officer.getApprovalLimit())>0)throw new UnauthorizedApprovalException("Officer approval limit is inadequate.");
            refund.setStatus("APPROVED");
            System.out.println("Refund approved.");
        }
    }

    private static void clearanceWorkflow()throws Exception{
        if(clearanceCount>=clearances.length)throw new DuplicateRecordException("Clearance capacity reached.");
        System.out.println("STEP 1 OF 4 - IDENTIFICATION / PREREQUISITE");
        String id=line("Clearance ID [String, unique]: ");
        for(int i=0;i<clearanceCount;i++)if(clearances[i].getClearanceId().equals(id))throw new DuplicateRecordException("Duplicate clearance ID.");
        System.out.println("STEP 2 OF 4 - TAXPAYER");
        RegisteredTaxpayer taxpayer=selectTaxpayer();
        if(!taxpayer.isActive())throw new ValidationException("Taxpayer must be active.");
        boolean overdue=false;
        for(int i=0;i<obligationCount;i++){
            TaxObligation obligation=obligations[i];
            if(obligation.getTaxpayer()==taxpayer&&obligation.getDueDate().isBefore(LocalDate.now())){
                boolean paid=true;
                for(int j=0;j<declarationCount;j++)if(declarations[j].getObligation()==obligation){
                    paid=false;
                    for(int k=0;k<assessmentCount;k++)if(assessments[k].getDeclaration()==declarations[j]&&"CONFIRMED".equals(assessments[k].getStatus())&&balance(assessments[k]).signum()==0)paid=true;
                }
                if(!paid)overdue=true;
            }
        }
        for(int i=0;i<declarationCount;i++)if(declarations[i].getObligation().getTaxpayer()==taxpayer&&("FILED".equals(declarations[i].getStatus())||"LATE".equals(declarations[i].getStatus())) )throw new InvalidStatusTransitionException("Unresolved declaration prevents clearance.");
        if(overdue)throw new InvalidStatusTransitionException("Outstanding overdue obligation prevents clearance.");
        System.out.println("STEP 3 OF 4 - DATES");
        LocalDate request=date("Request date [YYYY-MM-DD]: ");
        if(request.isAfter(LocalDate.now()))throw new ValidationException("Future request date is not allowed.");
        LocalDate expiry=date("Expiry date [YYYY-MM-DD]: ");
        if(!expiry.isAfter(request))throw new ValidationException("Expiry must be after request date.");
        if(officerCount==0)throw new PrerequisiteMissingException("No revenue officer exists.");
        String staff=line("Approving officer staff number: ");
        RevenueOfficer officer=null;
        for(int i=0;i<officerCount;i++)if(officers[i].getStaffNumber().equals(staff)){officer=officers[i];break;}
        if(officer==null)throw new RecordNotFoundException("Officer not found.");
        if(!officer.isActive())throw new UnauthorizedApprovalException("Officer is inactive.");
        String status="APPROVED";
        TaxClearance clearance=new TaxClearance(id,taxpayer,request,expiry,status,officer);
        clearance.validate();
        String[]review={id,taxpayer.getTin(),request.toString(),expiry.toString(),status,officer.getStaffNumber()};
        if(!reviewSave("REVIEW TAX CLEARANCE",review))throw new InvalidStatusTransitionException("Operation cancelled.");
        clearances[clearanceCount++]=clearance;
        System.out.println("Tax clearance approved.");
    }

    private static void viewAll(){
        System.out.println("INDIVIDUAL TAXPAYERS");
        for(int i=0;i<individualCount;i++)individuals[i].printDetails();
        System.out.println("CORPORATE TAXPAYERS");
        for(int i=0;i<corporateCount;i++)corporations[i].printDetails();
        System.out.println("REVENUE OFFICERS");
        for(int i=0;i<officerCount;i++)officers[i].printDetails();
        System.out.println("TAX TYPES");
        for(int i=0;i<taxTypeCount;i++)taxTypes[i].printDetails();
        System.out.println("OBLIGATIONS");
        for(int i=0;i<obligationCount;i++)obligations[i].printDetails();
        System.out.println("DECLARATIONS");
        for(int i=0;i<declarationCount;i++)declarations[i].printDetails();
        System.out.println("ASSESSMENTS");
        for(int i=0;i<assessmentCount;i++)assessments[i].printDetails();
        System.out.println("PAYMENTS");
        for(int i=0;i<paymentCount;i++)payments[i].printDetails();
        System.out.println("PENALTIES");
        for(int i=0;i<penaltyCount;i++)penalties[i].printDetails();
        System.out.println("REFUNDS");
        for(int i=0;i<refundCount;i++)refunds[i].printDetails();
        System.out.println("CLEARANCES");
        for(int i=0;i<clearanceCount;i++)clearances[i].printDetails();
    }

    private static void viewDeclarationHistory(){
        for(int i=0;i<declarationCount;i++)declarations[i].printDetails();
        if(declarationCount==0)System.out.println("No declarations.");
    }

    private static void viewAssessmentHistory(){
        for(int i=0;i<assessmentCount;i++)assessments[i].printDetails();
        if(assessmentCount==0)System.out.println("No assessments.");
    }

    private static void searchRecord()throws Exception{
        String id=line("Search ID or TIN: ");
        boolean found=false;
        for(int i=0;i<individualCount;i++)if(individuals[i].getId().equals(id)||individuals[i].getTin().equals(id)){individuals[i].printDetails();found=true;}
        for(int i=0;i<corporateCount;i++)if(corporations[i].getId().equals(id)||corporations[i].getTin().equals(id)){corporations[i].printDetails();found=true;}
        for(int i=0;i<officerCount;i++)if(officers[i].getId().equals(id)||officers[i].getStaffNumber().equals(id)){officers[i].printDetails();found=true;}
        for(int i=0;i<taxTypeCount;i++)if(taxTypes[i].getId().equals(id)||taxTypes[i].getTaxCode().equals(id)){taxTypes[i].printDetails();found=true;}
        for(int i=0;i<obligationCount;i++)if(obligations[i].getId().equals(id)){obligations[i].printDetails();found=true;}
        for(int i=0;i<declarationCount;i++)if(declarations[i].getId().equals(id)){declarations[i].printDetails();found=true;}
        for(int i=0;i<assessmentCount;i++)if(assessments[i].getId().equals(id)){assessments[i].printDetails();found=true;}
        for(int i=0;i<paymentCount;i++)if(payments[i].getId().equals(id)||payments[i].getPaymentReference().equals(id)){payments[i].printDetails();found=true;}
        for(int i=0;i<penaltyCount;i++)if(penalties[i].getId().equals(id)){penalties[i].printDetails();found=true;}
        for(int i=0;i<refundCount;i++)if(refunds[i].getId().equals(id)){refunds[i].printDetails();found=true;}
        for(int i=0;i<clearanceCount;i++)if(clearances[i].getId().equals(id)){clearances[i].printDetails();found=true;}
        if(!found)throw new RecordNotFoundException("No matching record.");
    }

    private static void updateRecord()throws Exception{
        String id=line("Record ID / TIN / staff number / tax code: ");
        for(int i=0;i<individualCount;i++)if(individuals[i].getId().equals(id)||individuals[i].getTin().equals(id)){
            String status;
            while(true){status=line("New taxpayer status [ACTIVE/SUSPENDED/CLOSED]: ").toUpperCase();if(status.equals("ACTIVE")||status.equals("SUSPENDED")||status.equals("CLOSED"))break;System.out.println("Error: invalid status.");}
            individuals[i].setTaxpayerStatus(status);System.out.println("Individual taxpayer updated.");return;
        }
        for(int i=0;i<corporateCount;i++)if(corporations[i].getId().equals(id)||corporations[i].getTin().equals(id)){
            String status;
            while(true){status=line("New taxpayer status [ACTIVE/SUSPENDED/CLOSED]: ").toUpperCase();if(status.equals("ACTIVE")||status.equals("SUSPENDED")||status.equals("CLOSED"))break;System.out.println("Error: invalid status.");}
            corporations[i].setTaxpayerStatus(status);System.out.println("Corporate taxpayer updated.");return;
        }
        for(int i=0;i<officerCount;i++)if(officers[i].getId().equals(id)||officers[i].getStaffNumber().equals(id)){
            boolean active=yesNo("Officer active [YES/NO]: ");officers[i].setActive(active);System.out.println("Officer updated.");return;
        }
        for(int i=0;i<taxTypeCount;i++)if(taxTypes[i].getId().equals(id)||taxTypes[i].getTaxCode().equals(id)){
            boolean active=yesNo("Tax type active [YES/NO]: ");taxTypes[i].setActive(active);System.out.println("Tax type updated.");return;
        }
        throw new RecordNotFoundException("No eligible record found.");
    }

    private static void taxpayerStatement()throws Exception{
        RegisteredTaxpayer taxpayer=selectTaxpayer();
        System.out.println("STATEMENT FOR "+taxpayer.getTin()+" - "+taxpayer.getDisplayName());
        BigDecimal total=BigDecimal.ZERO;
        for(int i=0;i<obligationCount;i++)if(obligations[i].getTaxpayer()==taxpayer){
            obligations[i].printDetails();
            for(int j=0;j<declarationCount;j++)if(declarations[j].getObligation()==obligations[i])declarations[j].printDetails();
            for(int j=0;j<assessmentCount;j++)if(assessments[j].getDeclaration().getObligation()==obligations[i]){
                assessments[j].printDetails();
                if("CONFIRMED".equals(assessments[j].getStatus()))total=total.add(balance(assessments[j]));
            }
        }
        System.out.println("Statement outstanding total: "+total.setScale(2,RoundingMode.HALF_UP).toPlainString());
    }

    private static void outstandingBalances(){
        System.out.println("OUTSTANDING BALANCES");
        BigDecimal grand=BigDecimal.ZERO;
        for(int i=0;i<assessmentCount;i++)if("CONFIRMED".equals(assessments[i].getStatus())){
            BigDecimal balance=balance(assessments[i]);
            if(balance.signum()>0){
                RegisteredTaxpayer taxpayer=assessments[i].getDeclaration().getObligation().getTaxpayer();
                System.out.println(taxpayer.getTin()+" | "+assessments[i].getAssessmentId()+" | "+balance.toPlainString());
                grand=grand.add(balance);
            }
        }
        System.out.println("Grand outstanding: "+grand.toPlainString());
    }

    private static void taxReports(){
        System.out.println("TAX REPORTS");
        BigDecimal assessed=BigDecimal.ZERO;
        BigDecimal paid=BigDecimal.ZERO;
        BigDecimal penaltyTotal=BigDecimal.ZERO;
        BigDecimal refundTotal=BigDecimal.ZERO;
        for(int i=0;i<assessmentCount;i++){assessed=assessed.add(assessments[i].getTotal());paid=paid.add(confirmedPayments(assessments[i]));}
        for(int i=0;i<penaltyCount;i++)penaltyTotal=penaltyTotal.add(penalties[i].getPenaltyAmount());
        for(int i=0;i<refundCount;i++)if("APPROVED".equals(refunds[i].getStatus()))refundTotal=refundTotal.add(refunds[i].getRequestedAmount());
        System.out.println("Taxpayers: "+(individualCount+corporateCount));
        System.out.println("Tax types: "+taxTypeCount);
        System.out.println("Obligations: "+obligationCount);
        System.out.println("Declarations: "+declarationCount);
        System.out.println("Total assessed: "+assessed.toPlainString());
        System.out.println("Confirmed payments: "+paid.toPlainString());
        System.out.println("Penalties: "+penaltyTotal.toPlainString());
        System.out.println("Approved refunds: "+refundTotal.toPlainString());
    }

    private static void demonstratePolymorphism(){
        TaxParty[] parties=new TaxParty[individualCount+corporateCount+officerCount];
        Identifiable[] identifiable=new Identifiable[individualCount+corporateCount+officerCount+taxTypeCount];
        int partyIndex=0;
        for(int i=0;i<individualCount;i++){parties[partyIndex]=individuals[i];identifiable[partyIndex]=individuals[i];partyIndex++;}
        for(int i=0;i<corporateCount;i++){parties[partyIndex]=corporations[i];identifiable[partyIndex]=corporations[i];partyIndex++;}
        for(int i=0;i<officerCount;i++){parties[partyIndex]=officers[i];identifiable[partyIndex]=officers[i];partyIndex++;}
        int identifiableIndex=partyIndex;
        for(int i=0;i<taxTypeCount;i++){identifiable[identifiableIndex]=taxTypes[i];identifiableIndex++;}
        System.out.println("TaxParty polymorphism:");
        for(int i=0;i<partyIndex;i++)System.out.println(parties[i].getDisplayName()+" | "+parties[i].getSummary());
        System.out.println("Identifiable polymorphism:");
        for(int i=0;i<identifiableIndex;i++)System.out.println(identifiable[i].getId()+" | "+identifiable[i].getDisplayName()+" | active="+identifiable[i].isActive());
    }
}
