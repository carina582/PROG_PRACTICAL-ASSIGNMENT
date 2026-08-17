import model.Patient;
import model.PatientCategory;
import model.Inpatient;
import service.PatientService;
import service.BedService;
import service.ReportService;
import exception.DuplicatePatientException;
import exception.PatientNotFoundException;
import exception.BedNotAvailableException;

import java.util.Scanner;

public class Main {
    private static PatientService patientService = new PatientService();
    private static BedService bedService = new BedService(patientService);
    private static ReportService reportService = new ReportService(patientService, bedService);
    private static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {
        System.out.println("==============================");
        System.out.println("  MEDICARE HOSPITAL");
        System.out.println("  PATIENT ADMISSION SYSTEM");
        System.out.println("==============================");

        // Add some sample data for testing
        initializeSampleData();

        boolean running = true;
        while (running) {
            displayMainMenu();
            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    patientManagementMenu();
                    break;
                case 2:
                    bedManagementMenu();
                    break;
                case 3:
                    reportsMenu();
                    break;
                case 4:
                    System.out.println("Exiting system. Goodbye!");
                    running = false;
                    break;
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
        }
        scanner.close();
    }

    private static void initializeSampleData() {
        try {
            // Sample patients
            Patient p1 = new Patient("P001", "John", "Doe", 45, "Male", "Hypertension", PatientCategory.INPATIENT);
            Patient p2 = new Patient("P002", "Jane", "Smith", 32, "Female", "Diabetes", PatientCategory.OUTPATIENT);
            Patient p3 = new Patient("P003", "Bob", "Johnson", 67, "Male", "Heart Disease", PatientCategory.INPATIENT);
            Patient p4 = new Patient("P004", "Alice", "Williams", 28, "Female", "Asthma", PatientCategory.EMERGENCY);

            patientService.registerPatient(p1);
            patientService.registerPatient(p2);
            patientService.registerPatient(p3);
            patientService.registerPatient(p4);

            // Allocate beds for inpatients
            bedService.allocateBed("P001", "B01");
            bedService.allocateBed("P003", "B03");

        } catch (Exception e) {
            System.out.println("Error initializing sample data: " + e.getMessage());
        }
    }

    private static void displayMainMenu() {
        System.out.println("\n=== MAIN MENU ===");
        System.out.println("1. Patient Management");
        System.out.println("2. Bed Management");
        System.out.println("3. Reports");
        System.out.println("4. Exit");
    }

    private static void patientManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== PATIENT MANAGEMENT ===");
            System.out.println("1. Register New Patient");
            System.out.println("2. Search Patient");
            System.out.println("3. Update Patient");
            System.out.println("4. Delete Patient");
            System.out.println("5. Display All Patients");
            System.out.println("6. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    registerPatient();
                    break;
                case 2:
                    searchPatient();
                    break;
                case 3:
                    updatePatient();
                    break;
                case 4:
                    deletePatient();
                    break;
                case 5:
                    reportService.displayAllPatients();
                    break;
                case 6:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void registerPatient() {
        System.out.println("\n=== REGISTER NEW PATIENT ===");

        try {
            String id = getStringInput("Enter Patient ID: ");

            // Check for duplicate
            if (patientService.patientExists(id)) {
                System.out.println("Error: Patient ID already exists.");
                return;
            }

            String firstName = getStringInput("Enter First Name: ");
            String lastName = getStringInput("Enter Last Name: ");
            int age = getIntInput("Enter Age: ");
            String gender = getStringInput("Enter Gender (M/F): ");
            String condition = getStringInput("Enter Medical Condition: ");

            System.out.println("Select Patient Category:");
            System.out.println("1. Inpatient");
            System.out.println("2. Outpatient");
            System.out.println("3. Emergency");
            int catChoice = getIntInput("Enter choice (1-3): ");

            PatientCategory category;
            switch (catChoice) {
                case 1: category = PatientCategory.INPATIENT; break;
                case 2: category = PatientCategory.OUTPATIENT; break;
                case 3: category = PatientCategory.EMERGENCY; break;
                default:
                    System.out.println("Invalid category. Defaulting to Outpatient.");
                    category = PatientCategory.OUTPATIENT;
            }

            Patient patient = new Patient(id, firstName, lastName, age, gender, condition, category);

            // If inpatient, allocate bed
            if (category == PatientCategory.INPATIENT) {
                System.out.println("\nAvailable beds: " + bedService.getAvailableBeds());
                String bedNumber = getStringInput("Enter Bed Number to allocate: ");

                // Register patient first
                patientService.registerPatient(patient);

                // Then allocate bed
                bedService.allocateBed(id, bedNumber);
                System.out.println("Patient registered and bed allocated successfully!");
            } else {
                patientService.registerPatient(patient);
                System.out.println("Patient registered successfully!");
            }

        } catch (DuplicatePatientException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
            // If bed allocation fails, remove the patient if they were registered
            try {
                patientService.deletePatient(getStringInput("Enter Patient ID to remove: "));
            } catch (Exception ex) {
                // Ignore
            }
        } catch (Exception e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void searchPatient() {
        System.out.println("\n=== SEARCH PATIENT ===");
        String id = getStringInput("Enter Patient ID: ");
        try {
            Patient patient = patientService.searchPatient(id);
            System.out.println("\nPatient found:");
            patient.displayDetails();
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void updatePatient() {
        System.out.println("\n=== UPDATE PATIENT ===");
        String id = getStringInput("Enter Patient ID to update: ");

        try {
            Patient existing = patientService.searchPatient(id);
            System.out.println("Current details:");
            existing.displayDetails();

            System.out.println("\nEnter new details (press Enter to keep current value):");

            String firstName = getStringInputOptional("First Name [" + existing.getFirstName() + "]: ");
            String lastName = getStringInputOptional("Last Name [" + existing.getLastName() + "]: ");
            String ageStr = getStringInputOptional("Age [" + existing.getAge() + "]: ");
            String gender = getStringInputOptional("Gender [" + existing.getGender() + "]: ");
            String condition = getStringInputOptional("Medical Condition [" + existing.getMedicalCondition() + "]: ");

            String newFirstName = firstName.isEmpty() ? existing.getFirstName() : firstName;
            String newLastName = lastName.isEmpty() ? existing.getLastName() : lastName;
            int newAge = ageStr.isEmpty() ? existing.getAge() : Integer.parseInt(ageStr);
            String newGender = gender.isEmpty() ? existing.getGender() : gender;
            String newCondition = condition.isEmpty() ? existing.getMedicalCondition() : condition;

            Patient updated = new Patient(id, newFirstName, newLastName, newAge, newGender, newCondition, existing.getCategory());
            patientService.updatePatient(id, updated);
            System.out.println("Patient updated successfully!");

        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (NumberFormatException e) {
            System.out.println("Error: Invalid age format.");
        }
    }

    private static void deletePatient() {
        System.out.println("\n=== DELETE PATIENT ===");
        String id = getStringInput("Enter Patient ID to delete: ");

        try {
            // Check if patient has a bed allocated
            try {
                bedService.releaseBed(id);
            } catch (PatientNotFoundException e) {
                // Patient doesn't have a bed, that's fine
            }

            patientService.deletePatient(id);
            System.out.println("Patient deleted successfully!");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void bedManagementMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== BED MANAGEMENT ===");
            System.out.println("1. Allocate Bed");
            System.out.println("2. Release Bed");
            System.out.println("3. Display Ward Layout");
            System.out.println("4. Display Available Beds");
            System.out.println("5. Display Occupied Beds");
            System.out.println("6. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    allocateBed();
                    break;
                case 2:
                    releaseBed();
                    break;
                case 3:
                    bedService.displayWardLayout();
                    break;
                case 4:
                    reportService.displayAvailableBeds();
                    break;
                case 5:
                    reportService.displayOccupiedBeds();
                    break;
                case 6:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    private static void allocateBed() {
        System.out.println("\n=== ALLOCATE BED ===");
        String patientId = getStringInput("Enter Patient ID: ");

        try {
            Patient patient = patientService.searchPatient(patientId);

            if (patient.getCategory() != PatientCategory.INPATIENT) {
                System.out.println("Error: Only inpatients can be allocated a bed.");
                return;
            }

            if (bedService.areAllBedsOccupied()) {
                System.out.println("Error: No beds available in the ward.");
                return;
            }

            System.out.println("Available beds: " + bedService.getAvailableBeds());
            String bedNumber = getStringInput("Enter Bed Number to allocate: ");

            bedService.allocateBed(patientId, bedNumber);
            System.out.println("Bed allocated successfully!");

        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (BedNotAvailableException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        } catch (IllegalStateException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void releaseBed() {
        System.out.println("\n=== RELEASE BED ===");
        String patientId = getStringInput("Enter Patient ID to discharge: ");

        try {
            bedService.releaseBed(patientId);
            System.out.println("Bed released successfully!");
        } catch (PatientNotFoundException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void reportsMenu() {
        boolean back = false;
        while (!back) {
            System.out.println("\n=== REPORTS ===");
            System.out.println("1. Display All Patients");
            System.out.println("2. Display Available Beds");
            System.out.println("3. Display Occupied Beds");
            System.out.println("4. Display Total Patients");
            System.out.println("5. Display Total Occupied Beds");
            System.out.println("6. Display Ward Occupancy Percentage");
            System.out.println("7. Generate Full Ward Report");
            System.out.println("8. Back to Main Menu");

            int choice = getIntInput("Enter your choice: ");

            switch (choice) {
                case 1:
                    reportService.displayAllPatients();
                    break;
                case 2:
                    reportService.displayAvailableBeds();
                    break;
                case 3:
                    reportService.displayOccupiedBeds();
                    break;
                case 4:
                    reportService.displayTotalPatients();
                    break;
                case 5:
                    reportService.displayTotalOccupiedBeds();
                    break;
                case 6:
                    reportService.displayOccupancyPercentage();
                    break;
                case 7:
                    reportService.generateFullReport();
                    break;
                case 8:
                    back = true;
                    break;
                default:
                    System.out.println("Invalid choice.");
            }
        }
    }

    // Helper methods for input
    private static String getStringInput(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static String getStringInputOptional(String prompt) {
        System.out.print(prompt);
        return scanner.nextLine().trim();
    }

    private static int getIntInput(String prompt) {
        while (true) {
            try {
                System.out.print(prompt);
                return Integer.parseInt(scanner.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a number.");
            }
        }
    }
}