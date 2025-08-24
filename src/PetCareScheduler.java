import java.io.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

public class PetCareScheduler {
    private static final Scanner scanner = new Scanner(System.in);
    private static final List<Pet> pets = new ArrayList<>();

    public static void main(String[] args) {
        try {
            loadPetsFromFile();
        }
        catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading pets from file.");
        }
        while (true) {
            System.out.println("Welcome to pet care scheduler! Please select an option:");
            System.out.println("1. Register a pet");
            System.out.println("2. Schedule an appointment");
            System.out.println("3. Display records");
            System.out.println("4. Generate a report");
            System.out.println("5. Exit");

            String option = scanner.nextLine();

            switch (option) {
                case "1":
                    registerPet();
                    break;
                case "2":
                    scheduleAppointment();
                    break;
                case "3":
                    displayRecords();
                    break;
                case "4":
                    generateReport();
                    break;
                case "5":
                    System.out.println("Goodbye!");
                    return;
                default:
                    System.out.println("Invalid option. Please try again.");
                    break;
            }
        }
    }

    private static void registerPet() {
        try {
            System.out.print("Please enter the pet's ID:");
            String id = scanner.nextLine();
            for (Pet pet : pets) {
                if (pet.getId().equals(id)) {
                    System.err.println("Pet with ID " + id + " already exists.");
                    return;
                }
            }
            System.out.print("Please enter the pet's name:");
            String name = scanner.nextLine();
            System.out.print("Please enter the pet's breed:");
            String breed = scanner.nextLine();
            System.out.print("Please enter the pet's age:");
            int age = scanner.nextInt();
            scanner.nextLine();
            if (age <= 0) {
                System.out.println("Error: Age cannot be zero or lower than it.");
                return;
            }
            System.out.print("Please enter the pet's owner name:");
            String ownerName = scanner.nextLine();
            System.out.print("Please enter the pet's registration date(dd/MM/yyyy):");
            String registrationDateStr = scanner.nextLine();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate registrationDate = LocalDate.parse(registrationDateStr, formatter);
            Pet pet = new Pet(id, name, breed, age, ownerName, registrationDate);
            pets.add(pet);
            savePetsToFile();
            System.out.println("Pet registered successfully.");

        }
        catch (InputMismatchException e) {
            System.out.println("Error: Age must be an integer.");
        }
        catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date format. Please use dd/MM/yyyy.");
        }
    }

    private static void scheduleAppointment() {
        try {
            System.out.print("Please enter the pet's ID:");
            String id = scanner.nextLine();
            Pet foundPet = pets.stream().filter(pet -> pet.getId().equals(id))
                    .findFirst().orElse(null);
            if (foundPet == null) {
                System.out.println("Pet not found!");
                return;
            }
            System.out.print("Please enter the appointment type: ");
            String appointmentType = scanner.nextLine();
            System.out.print("Please enter the appointment date(dd/MM/yyyy): ");
            String appointmentDateStr = scanner.nextLine();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd/MM/yyyy");
            LocalDate appointmentDate = LocalDate.parse(appointmentDateStr, formatter);
            System.out.print("Please enter the appointment time(HH:mm): ");
            String appointmentTimeStr = scanner.nextLine();
            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
            LocalTime appointmentTime = LocalTime.parse(appointmentTimeStr, timeFormatter);
            if (appointmentDate.isBefore(LocalDate.now())) {
                System.out.println("Error: Appointment date cannot be before today's date.");
                return;
            }
            foundPet.addAppointment(new Appointment(appointmentType, appointmentDate, appointmentTime));
            System.out.println("Appointment scheduled successfully.");
        }
        catch (DateTimeParseException e) {
            System.out.println("Error: Invalid date/time format. Please use dd/MM/yyyy and HH:mm.");
        }
    }

    private static void displayRecords() {
        System.out.println("Which record do you want to display?");
        System.out.println("1: All Registered Pets");
        System.out.println("2: All Appointments of A Pet");
        System.out.println("3: Upcoming Appointments For All Pets");
        System.out.println("4: Appointment History For Each Pet");
        System.out.println("Anything Else: Exit");
        String option = scanner.nextLine();
        switch (option) {
            case "1":
                displayAllPets();
                break;
            case "2":
                displayAppointmentsOfAPet();
                break;
            case "3":
                displayUpcomingAppointmentsForAllPets();
                break;
            case "4":
                displayAppointmentHistoryForEachPet();
                break;
            default:
                System.out.println("Bye bye!");
                break;
        }
    }

    private static void displayAllPets() {
        for (Pet pet : pets) {
            System.out.println("Pet Id:" + pet.getId());
            System.out.println("Pet Name:" + pet.getName());
            System.out.println("Pet Owner: " + pet.getOwnerName());
            System.out.println();
        }
    }

    private static void displayAppointmentsOfAPet() {
        System.out.print("Please enter the pet's ID:");
        String id = scanner.nextLine();
        Pet foundPet = pets.stream().filter(pet -> pet.getId().equals(id))
                .findFirst().orElse(null);
        if (foundPet == null) {
            System.out.println("Pet not found!");
            return;
        }
        for (Appointment appointment : foundPet.getAppointments()) {
            System.out.println(appointment);
        }
    }

    private static void displayUpcomingAppointmentsForAllPets() {
        for (Pet pet : pets) {
            for (Appointment appointment : pet.getAppointments()) {
                System.out.println("Pet Id:" + pet.getId());
                System.out.println("Pet Name:" + pet.getName());
                if (appointment.getAppointmentDate().isAfter(LocalDate.now())) {
                    System.out.println(appointment);
                }
                System.out.println();
            }
        }
    }

    private static void displayAppointmentHistoryForEachPet() {
        for (Pet pet : pets) {
            for (Appointment appointment : pet.getAppointments()) {
                System.out.println("Pet Id:" + pet.getId());
                System.out.println("Pet Name:" + pet.getName());
                if (appointment.getAppointmentDate().isBefore(LocalDate.now())) {
                    System.out.println(appointment);
                }
                System.out.println();
            }
        }
    }

    private static void generateReport() {
        System.out.println("Which report you want to generate:");
        System.out.println("1: Pets with Upcoming Appointments Next Week");
        System.out.println("2: Pets Overdue For A Vet Visit for 6 Months");
        System.out.println("Anything Else: Exit");
        String option = scanner.nextLine();
        switch (option) {
            case "1":
                showPetsWithUpcomingAppointmentsNextWeek();
                break;
            case "2":
                showPetsOverdueForAVetVisitFor6Months();
                break;
            default:
                System.out.println("Bye bye!");
                break;
        }
    }

    private static void showPetsWithUpcomingAppointmentsNextWeek() {
        for (Pet pet : pets) {
            for (Appointment appointment : pet.getAppointments()) {
                if (appointment.getAppointmentDate().isAfter(LocalDate.now()) && appointment.getAppointmentDate().isBefore(LocalDate.now().plusWeeks(1))) {
                    System.out.println("Id: " + pet.getId());
                    System.out.println("Name: " + pet.getName());
                    System.out.println(appointment);
                }
            }
        }
    }

    private static void showPetsOverdueForAVetVisitFor6Months() {
        outer:
        for (Pet pet : pets) {
            for (Appointment appointment : pet.getAppointments()) {
                if (appointment.getAppointmentDate().isBefore(LocalDate.now()) && appointment.getAppointmentDate().isAfter(LocalDate.now().minusMonths(6))) {
                    continue outer;
                }
            }
            System.out.println("Id: " + pet.getId());
            System.out.println("Name: " + pet.getName());
            System.out.println();
        }
    }

    private static void savePetsToFile(){
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("pets.dat"))) {
            oos.writeObject(pets);
        }
        catch (IOException e) {
            System.out.println("Error saving pets to file.");
        }
    }

    // Load pets from file
    @SuppressWarnings("unchecked")
    private static void loadPetsFromFile() throws IOException, ClassNotFoundException {
        File file = new File("pets.dat");
        if (!file.exists()) return; // first run, no pets yet

        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<Pet> loadedPets = (List<Pet>) ois.readObject();
            pets.clear();
            pets.addAll(loadedPets);
        }
    }
}