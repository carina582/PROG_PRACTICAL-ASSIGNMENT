package service;

import model.Inpatient;
import model.Patient;
import exception.BedNotAvailableException;
import exception.PatientNotFoundException;

import java.util.*;

public class BedService {
    private Map<String, Inpatient> bedAllocations = new HashMap<>();
    private Set<String> occupiedBeds = new HashSet<>();
    private Set<String> availableBeds = new HashSet<>();
    private final int ROWS = 4;
    private final int COLS = 5;
    private final int TOTAL_BEDS = 20;

    private PatientService patientService;

    public BedService(PatientService patientService) {
        this.patientService = patientService;
        initializeBeds();
    }

    private void initializeBeds() {
        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                String bedNumber = String.format("B%02d", (row * COLS) + col + 1);
                availableBeds.add(bedNumber);
            }
        }
    }

    // Allocate an available bed to an inpatient
    public void allocateBed(String patientId, String bedNumber)
            throws PatientNotFoundException, BedNotAvailableException {

        // Check if patient exists
        Patient patient = patientService.searchPatient(patientId);

        // Check if patient is an inpatient
        if (patient.getCategory() != model.PatientCategory.INPATIENT) {
            throw new IllegalArgumentException("Only inpatients can be allocated a bed.");
        }

        // Check if bed is available
        if (!availableBeds.contains(bedNumber)) {
            throw new BedNotAvailableException("Bed " + bedNumber + " is not available.");
        }

        // Check if patient already has a bed
        if (bedAllocations.containsKey(patientId)) {
            throw new IllegalStateException("Patient already has a bed allocated.");
        }

        // Allocate bed
        availableBeds.remove(bedNumber);
        occupiedBeds.add(bedNumber);

        // Create Inpatient object
        Inpatient inpatient = new Inpatient(patient, "Ward 1", bedNumber);
        bedAllocations.put(patientId, inpatient);

        // Update patient in the system (convert to Inpatient)
        try {
            patientService.updatePatient(patientId, inpatient);
        } catch (PatientNotFoundException e) {
            // This shouldn't happen as we already validated
            throw new RuntimeException("Patient not found during update.");
        }
    }

    // Release a bed when a patient is discharged
    public void releaseBed(String patientId) throws PatientNotFoundException {
        if (!bedAllocations.containsKey(patientId)) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " does not have a bed allocated.");
        }

        Inpatient inpatient = bedAllocations.get(patientId);
        String bedNumber = inpatient.getBedNumber();

        // Remove from allocations
        bedAllocations.remove(patientId);
        occupiedBeds.remove(bedNumber);
        availableBeds.add(bedNumber);

        // Convert back to regular Patient
        Patient patient = new Patient(
                inpatient.getPatientId(),
                inpatient.getFirstName(),
                inpatient.getLastName(),
                inpatient.getAge(),
                inpatient.getGender(),
                inpatient.getMedicalCondition(),
                model.PatientCategory.INPATIENT
        );

        try {
            patientService.updatePatient(patientId, patient);
        } catch (PatientNotFoundException e) {
            // This shouldn't happen
            throw new RuntimeException("Patient not found during release.");
        }
    }

    // Display the complete ward layout
    public void displayWardLayout() {
        System.out.println("\n=== WARD LAYOUT ===");
        System.out.println("Legend: [Bxx] = Occupied, [bxx] = Available");
        System.out.println();

        for (int row = 0; row < ROWS; row++) {
            for (int col = 0; col < COLS; col++) {
                String bedNumber = String.format("B%02d", (row * COLS) + col + 1);
                if (occupiedBeds.contains(bedNumber)) {
                    System.out.print("[" + bedNumber + "] ");
                } else {
                    System.out.print("[" + bedNumber.toLowerCase() + "] ");
                }
            }
            System.out.println();
        }
        System.out.println();
    }

    // Display available beds
    public Set<String> getAvailableBeds() {
        return new HashSet<>(availableBeds);
    }

    // Display occupied beds
    public Set<String> getOccupiedBeds() {
        return new HashSet<>(occupiedBeds);
    }

    // Get total number of occupied beds
    public int getTotalOccupiedBeds() {
        return occupiedBeds.size();
    }

    // Get total number of available beds
    public int getTotalAvailableBeds() {
        return availableBeds.size();
    }

    // Check if all beds are occupied
    public boolean areAllBedsOccupied() {
        return occupiedBeds.size() == TOTAL_BEDS;
    }

    // Check if bed is occupied
    public boolean isBedOccupied(String bedNumber) {
        return occupiedBeds.contains(bedNumber);
    }

    // Get patient for a bed
    public Inpatient getPatientForBed(String bedNumber) {
        for (Inpatient inpatient : bedAllocations.values()) {
            if (inpatient.getBedNumber().equals(bedNumber)) {
                return inpatient;
            }
        }
        return null;
    }

    // Get all allocated inpatients
    public Collection<Inpatient> getAllAllocatedPatients() {
        return new ArrayList<>(bedAllocations.values());
    }
}