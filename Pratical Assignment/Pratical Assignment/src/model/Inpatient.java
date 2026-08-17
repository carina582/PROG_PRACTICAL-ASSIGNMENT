package model;

public class Inpatient extends Patient {
    private String wardNumber;
    private String bedNumber;

    // Constructor
    public Inpatient(String patientId, String firstName, String lastName,
                     int age, String gender, String medicalCondition,
                     String wardNumber, String bedNumber) {
        super(patientId, firstName, lastName, age, gender, medicalCondition,
                PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    // Additional constructor for creating from existing patient
    public Inpatient(Patient patient, String wardNumber, String bedNumber) {
        super(patient.getPatientId(), patient.getFirstName(),
                patient.getLastName(), patient.getAge(),
                patient.getGender(), patient.getMedicalCondition(),
                PatientCategory.INPATIENT);
        this.wardNumber = wardNumber;
        this.bedNumber = bedNumber;
    }

    // Getters and Setters
    public String getWardNumber() { return wardNumber; }
    public void setWardNumber(String wardNumber) { this.wardNumber = wardNumber; }

    public String getBedNumber() { return bedNumber; }
    public void setBedNumber(String bedNumber) { this.bedNumber = bedNumber; }

    @Override
    public void displayDetails() {
        super.displayDetails();
        System.out.println("Ward Number: " + wardNumber);
        System.out.println("Bed Number: " + bedNumber);
    }

    @Override
    public String toString() {
        return super.toString() +
                ", Inpatient{" +
                "wardNumber='" + wardNumber + '\'' +
                ", bedNumber='" + bedNumber + '\'' +
                '}';
    }
}