// src/cli/controller/ManagerController.java
package CLI;

import model.user.Manager;
import model.user.Student;
import model.user.Teacher;
import repository.StudentRepository;
import repository.TeacherRepository;
import service.ManagerService;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

/**
 * Handles CLI actions for Manager users.
 */
public class ManagerController implements UserController {
    private final ManagerService managerService;
    private final StudentRepository studentRepository;
    private final TeacherRepository teacherRepository;
    private final Scanner scan;

    public ManagerController(Manager currentUser,
                             ManagerService managerService,
                             StudentRepository studentRepository,TeacherRepository teacherrepo, Scanner scan) {
        this.scan = scan;
        this.managerService     = managerService;
        this.studentRepository  = studentRepository;
        this.teacherRepository = teacherrepo;
    }

    @Override
    public void showMenu() {
        System.out.printf("\n-- Manager Menu (%s) --\n",
                "");  // you can still print name/surname if you store them
        System.out.println("1) View user info");
        System.out.println("2) Delete user");
        System.out.println("3) Delete course");
        System.out.println("0) Log out");
        System.out.print("Choose an option: ");
    }

    @Override
    public boolean handleChoice(String choice) {
        try {
            switch (choice) {
                case "1": viewUserInfo();  return true;
                case "2": deleteUser();    return true;
                case "3": deleteCourse();  return true;
                case "0": return false;
                default:
                    System.out.println("Invalid option.");
                    return true;
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
            return true;
        }
    }

    private void viewUserInfo() throws IOException {
        // List all students
        List<Student> all = studentRepository.findAll();
        if (all.isEmpty()) {
            System.out.println("\n(no students registered)");

        }
        System.out.println("\nAll registered students:");
        for (Student s : all) {
            System.out.printf("  %s) %s %s%n",
                    s.getId(), s.getName(), s.getSurname());
        }

        List<Teacher> allt = teacherRepository.findAll();
        if (allt.isEmpty()) {
            System.out.println("\n(no teachers registered)");
            System.out.println("no user found");
            return;
        }
        System.out.println("\nAll registered teachers:");
        for (Teacher t : allt) {
            System.out.printf("  %s) %s %s%n",
                    t.getId(), t.getName(), t.getSurname());
        }

        // Prompt for one to inspect
        System.out.print("\nEnter User ID to view details (or 0 to cancel): ");
        String userId = scan.nextLine().trim();
        if ("0".equals(userId)) return;

        Object user = managerService.viewUserInfo(userId);
        if (user == null) {
            System.out.println("No user found with ID: " + userId);
        } else {
            System.out.println("\nUser details:");
            System.out.println(user.toString());
        }
    }

    private void deleteUser() throws IOException {
        // List all students
        List<Student> all = studentRepository.findAll();
        if (all.isEmpty()) {
            System.out.println("\n(no students registered)");

        }
        System.out.println("\nAll registered students:");
        for (Student s : all) {
            System.out.printf("  %s) %s %s%n",
                    s.getId(), s.getName(), s.getSurname());
        }
        List<Teacher> allt = teacherRepository.findAll();
        if (allt.isEmpty()) {
            System.out.println("\n(no teachers registered)");
            System.out.println("no user found");
            return;
        }
        System.out.println("\nAll registered teachers:");
        for (Teacher t : allt) {
            System.out.printf("  %s) %s %s%n",
                    t.getId(), t.getName(), t.getSurname());
        }
        // Prompt and delete
        System.out.print("Enter user ID to delete: ");
        String userId = scan.nextLine().trim();
        managerService.deleteUser(userId);
        System.out.println("User deleted: " + userId);
    }

    private void deleteCourse() throws IOException {
        // List all courses (omitted for brevity)…
        System.out.print("Enter course ID to delete: ");
        String courseId = scan.nextLine().trim();

        // This one line now does everything:
        managerService.deleteCourse(courseId);

        System.out.println("Course deleted (with videos removed and teacher updated): " + courseId);
    }
}
