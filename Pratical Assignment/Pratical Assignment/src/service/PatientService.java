package service;

import model.Patient;
import model.PatientCategory;
import exception.DuplicatePatientException;
import exception.PatientNotFoundException;

import java.util.*;
import java.util.stream.Collectors;

public class PatientService {
    private Map<String, Patient> patients = new HashMap<>();

    // Register a new patient
    public void registerPatient(Patient patient) throws DuplicatePatientException {
        if (patients.containsKey(patient.getPatientId())) {
            throw new DuplicatePatientException("Patient with ID " + patient.getPatientId() + " already exists.");
        }
        patients.put(patient.getPatientId(), patient);
    }

    // Search for a patient by ID
    public Patient searchPatient(String patientId) throws PatientNotFoundException {
        Patient patient = patients.get(patientId);
        if (patient == null) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " not found.");
        }
        return patient;
    }

    // Update patient details
    public void updatePatient(String patientId, Patient updatedPatient)
            throws PatientNotFoundException {
        if (!patients.containsKey(patientId)) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " not found.");
        }
        patients.put(patientId, updatedPatient);
    }

    // Delete a patient
    public Patient deletePatient(String patientId) throws PatientNotFoundException {
        Patient removed = patients.remove(patientId);
        if (removed == null) {
            throw new PatientNotFoundException("Patient with ID " + patientId + " not found.");
        }
        return removed;
    }

    // Display all patients
    public List<Patient> getAllPatients() {
        return new ArrayList<>(patients.values());
    }

    // Display patients sorted by surname
    public List<Patient> getPatientsSortedBySurname() {
        return patients.values().stream()
                .sorted(Comparator.comparing(Patient::getLastName))
                .collect(Collectors.toList());
    }

    // Display patients sorted by Patient ID
    public List<Patient> getPatientsSortedById() {
        return patients.values().stream()
                .sorted(Comparator.comparing(Patient::getPatientId))
                .collect(Collectors.toList());
    }

    // Get total number of patients
    public int getTotalPatients() {
        return patients.size();
    }

    // Get patients by category
    public List<Patient> getPatientsByCategory(PatientCategory category) {
        return patients.values().stream()
                .filter(p -> p.getCategory() == category)
                .collect(Collectors.toList());
    }

    // Check if patient exists
    public boolean patientExists(String patientId) {
        return patients.containsKey(patientId);
    }
}