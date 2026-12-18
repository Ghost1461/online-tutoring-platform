package CLI;
import model.Course;
import model.user.User;
import repository.TxtCourseRepository;
import service.CourseService;
import service.StudentService;
import service.TeacherService;
import service.ManagerService;


import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class VisitorController implements UserController {
    private final CourseService courseService;
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final ManagerService managerService;
    private final Scanner scan;

    private User authenticatedUser;

    public VisitorController(
            CourseService courseService,
            StudentService studentService,
            TeacherService teacherService,
            ManagerService managerService,
            Scanner scan
    ) {
        this.courseService = courseService;
        this.studentService  = studentService;
        this.teacherService  = teacherService;
        this.managerService  = managerService;
        this.scan            = scan;
    }

    @Override
    public void showMenu() {
        System.out.println("\n-- Visitor Menu --");
        System.out.println("1) Search for courses");
        System.out.println("2) Sign up / Log in");
        System.out.println("0) Exit");
        System.out.print("Choose an option: ");
    }

    @Override
    public boolean handleChoice(String choice) throws IOException {
        switch (choice) {
            case "1":
              searchCourses();
                return true;  // stay in visitor menu

            case "2":
                // Perform authentication; store the returned user
                authenticatedUser = (User) AuthHelper.handleAuth(
                        studentService,
                        teacherService,
                        managerService,
                        scan
                );
                return authenticatedUser == null; // stay in visitor menu when backing out

            case "0":
                return false; // exit application

            default:
                System.out.println("Invalid option.");
                return true;
        }
    }
    private void searchCourses() throws IOException {
        System.out.print("Enter keyword (leave empty to list all): ");
        String kw = scan.nextLine().trim();
        List<Course> courses = courseService.searchCourses(kw);
        if (courses.isEmpty()) {
            System.out.println("No courses found.");
        } else {
            System.out.println("Courses:");
            for (Course c : courses) {
                System.out.printf("%s) %s – $%.2f%n",
                        c.getId(), c.getTitle(), c.getPrice());
            }
        }
        System.out.println("if you want to enroll in a course please sign up or log in");
    }
    public User getAuthenticatedUser() {
        return authenticatedUser;
    }
}