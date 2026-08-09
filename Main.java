import java.io.*;
import java.util.*;

class Student {
    private String id;
    private String name;
    private String department;
    private String course;
    private double tuitionFees;
    private double waiver;
    private String supervision;
    private String result;

    public Student(String id, String name, String department, String course, double tuitionFees, double waiver, String supervision, String result) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.course = course;
        this.tuitionFees = tuitionFees;
        this.waiver = waiver;
        this.supervision = supervision;
        this.result = result;
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getCourse() { return course; }
    public double getTuitionFees() { return tuitionFees; }
    public double getWaiver() { return waiver; }
    public String getSupervision() { return supervision; }
    public String getResult() { return result; }

    public double getFinalFees() {
        return tuitionFees * (1.0 - (waiver / 100.0));
    }

    public String toCSV() {
        return id + "," + name + "," + department + "," + course + "," + tuitionFees + "," + waiver + "," + supervision + "," + result;
    }

    public static Student fromCSV(String csvLine) {
        String[] data = csvLine.split(",");
        if (data.length < 8) return null;
        try {
            return new Student(data[0].trim(), data[1].trim(), data[2].trim(), data[3].trim(),
                    Double.parseDouble(data[4].trim()), Double.parseDouble(data[5].trim()),
                    data[6].trim(), data[7].trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Override
    public String toString() {
        return String.format("| %-12s | %-18s | %-5s | %-8s | $%-9.2f | %-4.0f%% | $%-9.2f | %-15s | %-5s |",
                id, name, department, course, tuitionFees, waiver, getFinalFees(), supervision, result);
    }
}

class Teacher {
    private String teacherId;
    private String name;
    private String department;
    private String course;
    private String supervision;

    public Teacher(String teacherId, String name, String department, String course, String supervision) {
        this.teacherId = teacherId;
        this.name = name;
        this.department = department;
        this.course = course;
        this.supervision = supervision;
    }

    public String getTeacherId() { return teacherId; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public String getCourse() { return course; }
    public String getSupervision() { return supervision; }

    @Override
    public String toString() {
        return String.format("| %-8s | %-18s | %-5s | %-10s | %-22s |",
                teacherId, name, department, course, supervision);
    }
}

class StudentManagementSystem {
    private List<Student> studentList = new ArrayList<>();
    private List<Teacher> teacherList = new ArrayList<>();
    private final String CSV_FILE = "student.csv";
    private final String TXT_FILE = "result.txt";

    public StudentManagementSystem() {
        loadStudentsFromCSV();
        seedDefaultTeachers();
    }

    private void seedDefaultTeachers() {
        teacherList.add(new Teacher("T-101", "Shaila Shaznin", "CSE", "CSE-341", "All CSE Batch Students"));
    }

    public void enter_student(Student student) {
        studentList.add(student);
        saveStudentsToCSV();
        saveResultToTxt(student);
        printNotification("SUCCESS", "Student added successfully!");
    }

    public void enter_teacher(Teacher teacher) {
        teacherList.add(teacher);
        printNotification("SUCCESS", "Teacher info added successfully!");
    }

    public void remove_student(String id) {
        boolean removed = studentList.removeIf(s -> s.getId().equalsIgnoreCase(id));
        if (removed) {
            saveStudentsToCSV();
            rewriteResultTxt();
            printNotification("SUCCESS", "Student with ID " + id + " removed successfully!");
        } else {
            printNotification("ERROR", "Student ID not found.");
        }
    }

    public void show_result() {
        Main.centerPrint("==================================== ACADEMIC RESULTS ====================================");
        File file = new File(TXT_FILE);
        if (!file.exists()) {
            printNotification("WARNING", "result.txt file does not exist yet.");
            return;
        }

        Main.centerPrint("+--------------+--------------------+----------+--------+");
        Main.centerPrint(String.format("| %-12s | %-18s | %-8s | %-6s |", "Student ID", "Name", "Course", "CGPA"));
        Main.centerPrint("+--------------+--------------------+----------+--------+");

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            boolean hasData = false;
            while ((line = reader.readLine()) != null) {
                if (line.contains("Student ID:")) {
                    String[] parts = line.split("\\|");
                    if (parts.length >= 4) {
                        String id = parts[0].replace("Student ID:", "").trim();
                        String name = parts[1].replace("Name:", "").trim();
                        String course = parts[2].replace("Course:", "").trim();
                        String result = parts[3].replace("Result:", "").trim();
                        Main.centerPrint(String.format("| %-12s | %-18s | %-8s | %-6s |", id, name, course, result));
                        hasData = true;
                    }
                }
            }
            if (!hasData) {
                Main.centerPrint("|                      No records found in result.txt                     |");
            }
        } catch (IOException e) {
            printNotification("ERROR", "Error reading file.");
        }
        Main.centerPrint("+--------------+--------------------+----------+--------+");
    }

    public void displayAllStudents() {
        if (studentList.isEmpty()) {
            printNotification("INFO", "No student records available.");
            return;
        }
        String separator = "+--------------+--------------------+-------+----------+------------+-------+------------+-----------------+-------+";
        System.out.println();
        Main.centerPrint(separator);
        Main.centerPrint(String.format("| %-12s | %-18s | %-5s | %-8s | %-10s | %-5s | %-10s | %-15s | %-5s |",
                "ID", "Name", "Dept", "Course", "Tuition", "Waiv", "Final Fee", "Supervision", "CGPA"));
        Main.centerPrint(separator);
        for (Student s : studentList) {
            Main.centerPrint(s.toString());
        }
        Main.centerPrint(separator);
    }

    public void displayAllTeachers() {
        String separator = "+----------+--------------------+-------+------------+------------------------+";
        System.out.println();
        Main.centerPrint(separator);
        Main.centerPrint(String.format("| %-8s | %-18s | %-5s | %-10s | %-22s |", "ID", "Name", "Dept", "Course", "Supervision Role/List"));
        Main.centerPrint(separator);
        for (Teacher t : teacherList) {
            Main.centerPrint(t.toString());
        }
        Main.centerPrint(separator);
    }

    private void printNotification(String type, String message) {
        System.out.println();
        String content = "[" + type + "] " + message;
        int width = content.length() + 6;
        String border = "+" + "-".repeat(width - 2) + "+";
        Main.centerPrint(border);
        Main.centerPrint("|  " + content + "  |");
        Main.centerPrint(border);
    }

    private void saveStudentsToCSV() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(CSV_FILE))) {
            for (Student s : studentList) {
                pw.println(s.toCSV());
            }
        } catch (IOException e) {
            printNotification("ERROR", "Error writing to student.csv: " + e.getMessage());
        }
    }

    private void loadStudentsFromCSV() {
        File file = new File(CSV_FILE);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Student s = Student.fromCSV(line);
                if (s != null) studentList.add(s);
            }
        } catch (IOException e) {
            printNotification("ERROR", "Error reading student.csv: " + e.getMessage());
        }
    }

    private void saveResultToTxt(Student student) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TXT_FILE, true))) {
            pw.println("Student ID: " + student.getId() + " | Name: " + student.getName() + " | Course: " + student.getCourse() + " | Result: " + student.getResult());
        } catch (IOException e) {
            printNotification("ERROR", "Error writing to result.txt: " + e.getMessage());
        }
    }

    private void rewriteResultTxt() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(TXT_FILE))) {
            for (Student s : studentList) {
                pw.println("Student ID: " + s.getId() + " | Name: " + s.getName() + " | Course: " + s.getCourse() + " | Result: " + s.getResult());
            }
        } catch (IOException e) {
            printNotification("ERROR", "Error updating result.txt: " + e.getMessage());
        }
    }
}

public class Main {
    private static final int TERMINAL_WIDTH = 80;

    public static void centerPrint(String text) {
        if (text.length() >= TERMINAL_WIDTH) {
            System.out.println(text);
            return;
        }
        int padding = (TERMINAL_WIDTH - text.length()) / 2;
        String spaces = " ".repeat(padding);
        System.out.println(spaces + text);
    }

    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        StudentManagementSystem system = new StudentManagementSystem();

        while (true) {
            System.out.println();
            centerPrint("=================================");
            centerPrint("   STUDENT MANAGEMENT SYSTEM");
            centerPrint("=================================");
            centerPrint("1. Enter Student (Add)");
            centerPrint("2. Enter Teacher (Add)");
            centerPrint("3. Remove Student");
            centerPrint("4. Show Results (result.txt)");
            centerPrint("5. Show All Students");
            centerPrint("6. Show Teacher Info");
            centerPrint("7. Exit");
            centerPrint("---------------------------------");
            System.out.print("                                Select an option (1-7): ");

            int choice;
            try {
                choice = Integer.parseInt(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println();
                centerPrint("+------------------------------------------+");
                centerPrint("|  [ERROR] Invalid input. Enter a number.  |");
                centerPrint("+------------------------------------------+");
                continue;
            }

            switch (choice) {
                case 1:
                    System.out.print("Enter Student ID: ");
                    String id = sc.nextLine().trim();
                    System.out.print("Enter Name: ");
                    String name = sc.nextLine().trim();
                    System.out.print("Enter Department: ");
                    String dept = sc.nextLine().trim();
                    System.out.print("Enter Course: ");
                    String course = sc.nextLine().trim();
                    
                    double fees = readDoubleInput(sc, "Enter Tuition Fees ($): ");
                    double waiver = readDoubleInput(sc, "Enter Waiver (%): ");

                    System.out.print("Enter Supervision (Supervisor Name): ");
                    String supervisor = sc.nextLine().trim();
                    System.out.print("Enter Result (Grade/GPA): ");
                    String result = sc.nextLine().trim();

                    Student student = new Student(id, name, dept, course, fees, waiver, supervisor, result);
                    system.enter_student(student);
                    break;

                case 2:
                    System.out.print("Enter Teacher ID: ");
                    String tId = sc.nextLine().trim();
                    System.out.print("Enter Teacher Name: ");
                    String tName = sc.nextLine().trim();
                    System.out.print("Enter Department: ");
                    String tDept = sc.nextLine().trim();
                    System.out.print("Enter Course Taught: ");
                    String tCourse = sc.nextLine().trim();
                    System.out.print("Enter Supervision (Supervised Students/Groups): ");
                    String tSupervision = sc.nextLine().trim();

                    Teacher teacher = new Teacher(tId, tName, tDept, tCourse, tSupervision);
                    system.enter_teacher(teacher);
                    break;

                case 3:
                    System.out.print("Enter Student ID to remove: ");
                    String removeId = sc.nextLine().trim();
                    system.remove_student(removeId);
                    break;

                case 4:
                    system.show_result();
                    break;

                case 5:
                    system.displayAllStudents();
                    break;

                case 6:
                    system.displayAllTeachers();
                    break;

                case 7:
                    System.out.println();
                    centerPrint("+------------------------------------------+");
                    centerPrint("|    Exiting application. Goodbye!         |");
                    centerPrint("+------------------------------------------+");
                    sc.close();
                    return;

                default:
                    System.out.println();
                    centerPrint("+------------------------------------------+");
                    centerPrint("|  [WARNING] Choose an option from 1 to 7. |");
                    centerPrint("+------------------------------------------+");
            }
        }
    }

    private static double readDoubleInput(Scanner sc, String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                return Double.parseDouble(sc.nextLine().trim());
            } catch (NumberFormatException e) {
                System.out.println();
                centerPrint("+--------------------------------------------------+");
                centerPrint("|  [ERROR] Invalid numeric value. Try again.       |");
                centerPrint("+--------------------------------------------------+");
            }
        }
    }
}