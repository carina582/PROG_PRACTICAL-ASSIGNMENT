package service;

import model.Patient;
import model.Inpatient;
import model.PatientCategory;

import java.text.DecimalFormat;
import java.util.List;

public class ReportService {
    private PatientService patientService;
    private BedService bedService;
    private final int TOTAL_BEDS = 20;

    public ReportService(PatientService patientService, BedService bedService) {
        this.patientService = patientService;
        this.bedService = bedService;
    }

    // Display all registered patients
    public void displayAllPatients() {
        System.out.println("\n=== ALL REGISTERED PATIENTS ===");
        List<Patient> patients = patientService.getAllPatients();
        if (patients.isEmpty()) {
            System.out.println("No patients registered.");
            return;
        }

        for (Patient patient : patients) {
            patient.displayDetails();
            System.out.println("------------------------");
        }
    }

    // Display all available beds
    public void displayAvailableBeds() {
        System.out.println("\n=== AVAILABLE BEDS ===");
        java.util.Set<String> availableBeds = bedService.getAvailableBeds();
        if (availableBeds.isEmpty()) {
            System.out.println("No beds available.");
            return;
        }
        System.out.println("Available beds: " + String.join(", ", availableBeds));
        System.out.println("Total available: " + availableBeds.size());
    }

    // Display all occupied beds
    public void displayOccupiedBeds() {
        System.out.println("\n=== OCCUPIED BEDS ===");
        java.util.Set<String> occupiedBeds = bedService.getOccupiedBeds();
        if (occupiedBeds.isEmpty()) {
            System.out.println("No beds occupied.");
            return;
        }

        System.out.println("Occupied beds: " + String.join(", ", occupiedBeds));
        System.out.println("Total occupied: " + occupiedBeds.size());

        // Show which patient is in each bed
        System.out.println("\nBed Allocations:");
        for (String bedNumber : occupiedBeds) {
            Inpatient patient = bedService.getPatientForBed(bedNumber);
            if (patient != null) {
                System.out.println("  " + bedNumber + ": " +
                        patient.getFirstName() + " " + patient.getLastName() +
                        " (ID: " + patient.getPatientId() + ")");
            }
        }
    }

    // Display total number of registered patients
    public void displayTotalPatients() {
        System.out.println("\n=== TOTAL REGISTERED PATIENTS ===");
        int total = patientService.getTotalPatients();
        System.out.println("Total registered patients: " + total);

        // Breakdown by category
        int inpatients = patientService.getPatientsByCategory(PatientCategory.INPATIENT).size();
        int outpatients = patientService.getPatientsByCategory(PatientCategory.OUTPATIENT).size();
        int emergency = patientService.getPatientsByCategory(PatientCategory.EMERGENCY).size();

        System.out.println("  - Inpatients: " + inpatients);
        System.out.println("  - Outpatients: " + outpatients);
        System.out.println("  - Emergency: " + emergency);
    }

    // Display total number of occupied beds
    public void displayTotalOccupiedBeds() {
        System.out.println("\n=== TOTAL OCCUPIED BEDS ===");
        int occupied = bedService.getTotalOccupiedBeds();
        System.out.println("Total occupied beds: " + occupied + " / " + TOTAL_BEDS);
    }

    // Display ward occupancy percentage
    public void displayOccupancyPercentage() {
        System.out.println("\n=== WARD OCCUPANCY PERCENTAGE ===");
        int occupied = bedService.getTotalOccupiedBeds();
        double percentage = (double) occupied / TOTAL_BEDS * 100;
        DecimalFormat df = new DecimalFormat("#.##");
        System.out.println("Occupancy: " + df.format(percentage) + "%");
        System.out.println("Beds occupied: " + occupied + " / " + TOTAL_BEDS);

        // Simple occupancy bar
        int barLength = 20;
        int filled = (int) Math.round((double) occupied / TOTAL_BEDS * barLength);
        StringBuilder bar = new StringBuilder("[");
        for (int i = 0; i < barLength; i++) {
            bar.append(i < filled ? "█" : "░");
        }
        bar.append("]");
        System.out.println(bar.toString());
    }

    // Generate full ward report
    public void generateFullReport() {
        System.out.println("\n=== WARD REPORT ===");
        System.out.println("Date/Time: " + new java.util.Date());
        System.out.println("=".repeat(50));

        displayTotalPatients();
        System.out.println();
        displayTotalOccupiedBeds();
        System.out.println();
        displayOccupancyPercentage();
        System.out.println();
        bedService.displayWardLayout();
        System.out.println();
        displayAvailableBeds();
        System.out.println();
        displayOccupiedBeds();
    }
}