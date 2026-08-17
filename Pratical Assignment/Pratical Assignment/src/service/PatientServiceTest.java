package service;

import model.Patient;
import model.PatientCategory;
import exception.DuplicatePatientException;
import exception.PatientNotFoundException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.util.List;

public class PatientServiceTest {
    private PatientService service;

    @BeforeEach
    void setUp() {
        service = new PatientService();
    }

    @Test
    void testRegisterPatient() throws DuplicatePatientException {
        Patient patient = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        service.registerPatient(patient);

        assertEquals(1, service.getTotalPatients());
        assertTrue(service.patientExists("P001"));
    }

    @Test
    void testRegisterDuplicatePatient() throws DuplicatePatientException {
        Patient patient = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        service.registerPatient(patient);

        Patient duplicate = new Patient("P001", "Jane", "Smith", 25, "Female", "Cold", PatientCategory.OUTPATIENT);
        assertThrows(DuplicatePatientException.class, () -> service.registerPatient(duplicate));
    }

    @Test
    void testSearchPatient() throws DuplicatePatientException, PatientNotFoundException {
        Patient patient = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        service.registerPatient(patient);

        Patient found = service.searchPatient("P001");
        assertNotNull(found);
        assertEquals("John", found.getFirstName());
    }

    @Test
    void testSearchPatientNotFound() {
        assertThrows(PatientNotFoundException.class, () -> service.searchPatient("P999"));
    }

    @Test
    void testUpdatePatient() throws DuplicatePatientException, PatientNotFoundException {
        Patient patient = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        service.registerPatient(patient);

        Patient updated = new Patient("P001", "John", "Smith", 31, "Male", "Flu", PatientCategory.OUTPATIENT);
        service.updatePatient("P001", updated);

        Patient found = service.searchPatient("P001");
        assertEquals("Smith", found.getLastName());
        assertEquals(31, found.getAge());
        assertEquals("Flu", found.getMedicalCondition());
    }

    @Test
    void testUpdatePatientNotFound() {
        Patient patient = new Patient("P999", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        assertThrows(PatientNotFoundException.class, () -> service.updatePatient("P999", patient));
    }

    @Test
    void testDeletePatient() throws DuplicatePatientException, PatientNotFoundException {
        Patient patient = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        service.registerPatient(patient);

        Patient deleted = service.deletePatient("P001");
        assertNotNull(deleted);
        assertEquals("P001", deleted.getPatientId());
        assertEquals(0, service.getTotalPatients());
    }

    @Test
    void testDeletePatientNotFound() {
        assertThrows(PatientNotFoundException.class, () -> service.deletePatient("P999"));
    }

    @Test
    void testGetAllPatients() throws DuplicatePatientException {
        Patient p1 = new Patient("P001", "John", "Doe", 30, "Male", "Fever", PatientCategory.OUTPATIENT);
        Patient p2 = new Patient("P002", "Jane", "Smith", 25, "Female", "Cold", PatientCategory.INPATIENT);
        service.registerPatient(p1);
        service.registerPatient(p2);

        List<Patient> patients = service.getAllPatients();
        Object assertEquals;
    }
}