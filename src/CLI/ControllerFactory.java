// src/cli/controller/ControllerFactory.java
package CLI;

import model.user.User;
import model.user.Student;
import model.user.Teacher;
import model.user.Manager;
import repository.StudentRepository;
import repository.TeacherRepository;
import repository.TxtCourseRepository;
import repository.TxtVideoRepository;
import service.StudentService;
import service.TeacherService;
import service.ManagerService;
import service.CourseService;
import service.VideoService;

import java.util.Scanner;

/**
 * Factory to create the appropriate UserController based on user role,
 * and provide access to core services for authentication.
 */
public class ControllerFactory {
    private final StudentService studentService;
    private final TeacherService teacherService;
    private final ManagerService managerService;
    private final CourseService courseService;
    private final VideoService videoService;
    private final TxtCourseRepository courseRepo;
    private final StudentRepository studentRepository;
    private final TxtVideoRepository videoRepository;
    private final TeacherRepository teacherRepository;
    private final Scanner scan;

    public ControllerFactory(
            StudentService studentService,
            TeacherService teacherService,
            ManagerService managerService,
            CourseService courseService,
            VideoService videoService,
            TxtCourseRepository courseRepo, StudentRepository studentRepository, TxtVideoRepository videoRepository, TeacherRepository teacherRepository, Scanner scan
    ) {
        this.studentService = studentService;
        this.teacherService = teacherService;
        this.managerService = managerService;
        this.courseService = courseService;
        this.videoService = videoService;
        this.courseRepo = courseRepo;
        this.studentRepository = studentRepository;
        this.videoRepository = videoRepository;
        this.teacherRepository = teacherRepository;
        this.scan = scan;
    }

    /**
     * Returns a UserController for the given user, or a VisitorController if null.
     */
    public UserController getController(User user) {
        if (user == null) {
            return new VisitorController(courseService,studentService,teacherService,managerService,scan);
        }
        switch (user.getRole()) {
            case STUDENT:
                return new StudentController(
                        (Student) user,
                        studentService,
                        courseRepo,
                        courseService,
                        videoRepository, scan

                );
            case TEACHER:
                return new TeacherController(
                        (Teacher) user,
                        courseService,
                        videoService,
                        teacherService,
                        studentService,
                        courseRepo, scan
                );
            case MANAGER:
                return new ManagerController(
                        (Manager) user,
                        managerService,
                        studentRepository,
                        teacherRepository, scan
                );
            default:
                return new VisitorController(courseService,studentService,teacherService,managerService,scan);
        }
    }

    /**
     * Expose services for authentication flows
     */
    public StudentService getStudentService() {
        return studentService;
    }

    public TeacherService getTeacherService() {
        return teacherService;
    }

    public ManagerService getManagerService() {
        return managerService;
    }
}
