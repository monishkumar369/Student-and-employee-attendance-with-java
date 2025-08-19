import java.io.*;
import java.util.*;

// -------------------------------
// Abstraction
// -------------------------------
abstract class Person {
    private String id;
    private String name;

    public Person(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public String getId() { return id; }
    public String getName() { return name; }

    public abstract String getRole();

    @Override
    public String toString() {
        return getRole() + " [ID: " + id + ", Name: " + name + "]";
    }

    // Convert to line for saving in file
    public String toFileString() {
        return getRole() + "|" + id + "|" + name;
    }

    // Create Person object from file line
    public static Person fromFileString(String line) {
        String[] parts = line.split("\\|");
        if (parts.length < 3) return null;
        String role = parts[0];
        String id = parts[1];
        String name = parts[2];
        if (role.equals("Student")) {
            return new Student(id, name);
        } else {
            return new Employee(id, name);
        }
    }
}

// -------------------------------
// Inheritance
// -------------------------------
class Student extends Person {
    public Student(String id, String name) {
        super(id, name);
    }
    @Override
    public String getRole() { return "Student"; }
}

class Employee extends Person {
    public Employee(String id, String name) {
        super(id, name);
    }
    @Override
    public String getRole() { return "Employee"; }
}

// -------------------------------
// Attendance Manager
// -------------------------------
class AttendanceManager {
    private List<Person> people = new ArrayList<>();
    private Map<String, Map<String, String>> attendance = new HashMap<>();
    private String peopleFile = "people.txt";
    private String attendanceFile = "attendance.txt";

    public AttendanceManager() {
        loadPeople();
        loadAttendance();
    }

    // Add Student
    public void addStudent(String id, String name) {
        people.add(new Student(id, name));
        savePeople();
        System.out.println("Student added successfully!");
    }

    // Add Employee
    public void addEmployee(String id, String name) {
        people.add(new Employee(id, name));
        savePeople();
        System.out.println("Employee added successfully!");
    }

    // Show all people
    public void listPeople() {
        if (people.isEmpty()) {
            System.out.println("No people registered.");
        } else {
            for (Person p : people) {
                System.out.println(p);
            }
        }
    }

    // Mark attendance
    public void markAttendance(String pid, String date, String status) {
        boolean exists = false;
        for (Person p : people) {
            if (p.getId().equals(pid)) {
                exists = true;
                break;
            }
        }
        if (!exists) {
            System.out.println("Person not found!");
            return;
        }

        if (!attendance.containsKey(date)) {
            attendance.put(date, new HashMap<>());
        }
        attendance.get(date).put(pid, status);
        saveAttendance();
        System.out.println("Attendance marked successfully.");
    }

    // View attendance for a date
    public void viewAttendance(String date) {
        if (!attendance.containsKey(date)) {
            System.out.println("No attendance found for this date.");
            return;
        }
        System.out.println("Attendance for " + date + ":");
        Map<String, String> daily = attendance.get(date);
        for (Map.Entry<String, String> entry : daily.entrySet()) {
            String pid = entry.getKey();
            String status = entry.getValue();
            Person p = findPersonById(pid);
            if (p != null) {
                System.out.println(p.getName() + " (" + p.getRole() + "): " + status);
            }
        }
    }

    private Person findPersonById(String id) {
        for (Person p : people) {
            if (p.getId().equals(id)) return p;
        }
        return null;
    }

    // -------------------------------
    // File Handling
    // -------------------------------
    private void savePeople() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(peopleFile))) {
            for (Person p : people) {
                bw.write(p.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            System.out.println("Error saving people: " + e.getMessage());
        }
    }

    private void loadPeople() {
        File file = new File(peopleFile);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Person p = Person.fromFileString(line);
                if (p != null) people.add(p);
            }
        } catch (IOException e) {
            System.out.println("Error loading people: " + e.getMessage());
        }
    }

    private void saveAttendance() {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(attendanceFile))) {
            for (String date : attendance.keySet()) {
                for (Map.Entry<String, String> entry : attendance.get(date).entrySet()) {
                    String pid = entry.getKey();
                    String status = entry.getValue();
                    bw.write(date + "|" + pid + "|" + status);
                    bw.newLine();
                }
            }
        } catch (IOException e) {
            System.out.println("Error saving attendance: " + e.getMessage());
        }
    }

    private void loadAttendance() {
        File file = new File(attendanceFile);
        if (!file.exists()) return;
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split("\\|");
                if (parts.length < 3) continue;
                String date = parts[0];
                String pid = parts[1];
                String status = parts[2];
                if (!attendance.containsKey(date)) {
                    attendance.put(date, new HashMap<>());
                }
                attendance.get(date).put(pid, status);
            }
        } catch (IOException e) {
            System.out.println("Error loading attendance: " + e.getMessage());
        }
    }
}

// -------------------------------
// Main Program
// -------------------------------
public class AttendanceSystem {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        AttendanceManager manager = new AttendanceManager();

        while (true) {
            System.out.println("\n===== Attendance System =====");
            System.out.println("1. Add Student");
            System.out.println("2. Add Employee");
            System.out.println("3. Show All People");
            System.out.println("4. Mark Attendance");
            System.out.println("5. View Attendance");
            System.out.println("6. Exit");

            System.out.print("Enter choice: ");
            String choice = sc.nextLine();

            switch (choice) {
                case "1":
                    System.out.print("Enter Student ID: ");
                    String sid = sc.nextLine();
                    System.out.print("Enter Student Name: ");
                    String sname = sc.nextLine();
                    manager.addStudent(sid, sname);
                    break;
                case "2":
                    System.out.print("Enter Employee ID: ");
                    String eid = sc.nextLine();
                    System.out.print("Enter Employee Name: ");
                    String ename = sc.nextLine();
                    manager.addEmployee(eid, ename);
                    break;
                case "3":
                    manager.listPeople();
                    break;
                case "4":
                    System.out.print("Enter Person ID: ");
                    String pid = sc.nextLine();
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String date = sc.nextLine();
                    System.out.print("Enter Status (P/A/L): ");
                    String status = sc.nextLine();
                    manager.markAttendance(pid, date, status);
                    break;
                case "5":
                    System.out.print("Enter Date (YYYY-MM-DD): ");
                    String vdate = sc.nextLine();
                    manager.viewAttendance(vdate);
                    break;
                case "6":
                    System.out.println("Exiting...");
                    sc.close();
                    return;
                default:
                    System.out.println("Invalid choice, try again.");
            }
        }
    }
}
