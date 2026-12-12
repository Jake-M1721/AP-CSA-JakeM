package studentmain;
import java.util.ArrayList;
import java.util.Scanner;

// Driver class to manage students through a console menu
public class StudentMain {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ArrayList<Student> students = new ArrayList<>();

        // Add a sample student using the 3-course overloaded constructor
        Student st1 = new Student(
            "Bob", "Smith",
            new Course("Math", 85),
            new Course("Science", 90),
            new Course("History", 78)
        );
        students.add(st1);

        // Main menu loop
        boolean running = true;
        while (running) {
            System.out.println("\nOptions");
            System.out.println("1. Add a new student");
            System.out.println("2. View all students and scores");
            System.out.println("3. Update a student's test score");
            System.out.println("4. Exit");
            System.out.print("Choose an option: ");

            int choice = scanner.nextInt();
            scanner.nextLine(); // Clear leftover newline

            // Option 1: Create and add a new student with 3 test scores
            if (choice == 1) {
                System.out.print("Enter first name: ");
                String first = scanner.nextLine();
                System.out.print("Enter last name: ");
                String last = scanner.nextLine();

                Student newStudent = new Student(first, last);

                for (int i = 1; i <= 3; i++) {
                    System.out.print("Enter score for Course " + i + ": ");
                    int score = scanner.nextInt();
                    newStudent.setTestScore(i, score);
                }
                scanner.nextLine(); // Clear leftover newline

                students.add(newStudent);
                System.out.println("Student added successfully.");

            // Option 2: Display all students, their course scores, and averages
            } else if (choice == 2) {
                if (students.isEmpty()) {
                    System.out.println("No students in the system.");
                } else {
                    for (int i = 0; i < students.size(); i++) {
                        System.out.println("\n[ID: " + i + "]");
                        System.out.println(students.get(i));
                    }
                }

            // Option 3: Update a specific course score for an existing student
            } else if (choice == 3) {
                System.out.print("Enter student ID (0 to " + (students.size() - 1) + "): ");
                int id = scanner.nextInt();

                if (id >= 0 && id < students.size()) {
                    System.out.print("Enter course number (1, 2, or 3): ");
                    int courseNum = scanner.nextInt();
                    System.out.print("Enter new test score: ");
                    int newScore = scanner.nextInt();

                    students.get(id).setTestScore(courseNum, newScore);
                    System.out.println("Updated score: " + students.get(id).getTestScore(courseNum));
                } else {
                    System.out.println("Invalid student ID.");
                }

            // Option 4: Stop the loop and exit
            } else if (choice == 4) {
                running = false;
                System.out.println("Exiting...");

            // Catch invalid menu selections
            } else {
                System.out.println("Invalid option. Try again.");
            }
        }
        scanner.close();
    }
}

// Represents a student with a name and a list of 3 courses
class Student {
    private String firstName, lastName;
    private ArrayList<Course> courses;

    // Default constructor: empty name and 3 default courses (score 0)
    public Student() {
        this("", "");
    }

    // Name-only constructor: initializes 3 default courses (score 0)
    public Student(String first, String last) {
        this(first, last, new Course("Course 1"), new Course("Course 2"), new Course("Course 3"));
    }

    // Full constructor: sets name and stores 3 provided Course objects
    public Student(String first, String last, Course c1, Course c2, Course c3) {
        this.firstName = first;
        this.lastName = last;
        this.courses = new ArrayList<>();
        this.courses.add(c1);
        this.courses.add(c2);
        this.courses.add(c3);
    }

    // Updates the test score for course 1, 2, or 3 (adjusted to 0-based index)
    public void setTestScore(int courseNumber, int score) {
        if (courseNumber >= 1 && courseNumber <= courses.size()) {
            courses.get(courseNumber - 1).setScore(score);
        } else {
            System.out.println("Invalid course number. Use 1, 2, or 3.");
        }
    }

    // Returns the test score for course 1, 2, or 3 (or -1 if invalid)
    public int getTestScore(int courseNumber) {
        if (courseNumber >= 1 && courseNumber <= courses.size()) {
            return courses.get(courseNumber - 1).getScore();
        } else {
            System.out.println("Invalid course number. Use 1, 2, or 3.");
            return -1;
        }
    }

    // Calculates the floating-point average across all courses
    public double getAverage() {
        int sum = 0;
        for (Course c : courses) {
            sum += c.getScore();
        }
        return sum / (double) courses.size();
    }

// Formats student name, each course score, and the overall average
    @Override
    public String toString() {
        String result = "Student: " + firstName + " " + lastName + "\n";
        for (Course c : courses) {
        result += "  " + c + "\n";
    }
    result += String.format("  Average Score: %.2f", getAverage());
    return result;
    }
}

// Represents a single course with a name and one test score
class Course {
    private String courseName;
    private int score;

    // Default constructor: unnamed course with score 0
    public Course() {
        this("Unnamed Course", 0);
    }

    // Name-only constructor: sets course name with score 0
    public Course(String courseName) {
        this(courseName, 0);
    }

    // Full constructor: sets both course name and initial score
    public Course(String courseName, int score) {
        this.courseName = courseName;
        this.score = score;
    }

    // Score setter and getters
    public void setScore(int inScore) {
        this.score = inScore;
    }

    public int getScore() {
        return this.score;
    }

    public String getCourseName() {
        return this.courseName;
    }

    // Formats course output as "CourseName: score"
    @Override
    public String toString() {
        return courseName + ": " + score;
    }
}