// src/cli/CLIController.java
package CLI;

import model.user.User;
import service.StudentService;
import service.TeacherService;
import service.ManagerService;
import repository.TxtStudentRepository;
import repository.TxtTeacherRepository;
import repository.TxtManagerRepository;
import repository.TxtCourseRepository;
import repository.TxtVideoRepository;
import service.StudentServiceImpl;
import service.TeacherServiceImpl;
import service.ManagerServiceImpl;
import service.CourseService;
import service.CourseServiceImpl;
import service.VideoService;
import service.VideoServiceImpl;


import java.io.IOException;
import java.util.Scanner;

public class CLIController {
    private final ControllerFactory controllerFactory;
    private final Scanner scan = new Scanner(System.in);
    private User currentUser;
    private boolean running = true;

    public CLIController(String studentCsv,
                         String teacherCsv,
                         String managerCsv,
                         String courseCsv,
                         String videoCsv) throws IOException {
        // Repositories
        TxtStudentRepository studentRepo = new TxtStudentRepository(studentCsv);
        TxtTeacherRepository  teacherRepo = new TxtTeacherRepository(teacherCsv);
        TxtManagerRepository  managerRepo = new TxtManagerRepository(managerCsv);
        TxtCourseRepository   courseRepo  = new TxtCourseRepository(courseCsv);
        TxtVideoRepository    videoRepo   = new TxtVideoRepository(videoCsv);

        // Services
        StudentService studentService = new StudentServiceImpl(studentRepo);
        TeacherService teacherService = new TeacherServiceImpl(courseRepo,videoRepo,studentRepo,teacherRepo);
        ManagerService managerService = new ManagerServiceImpl(managerRepo,studentRepo,teacherRepo,courseRepo,videoRepo);
        CourseService  courseService  = new CourseServiceImpl(courseRepo,studentRepo);
        VideoService   videoService   = new VideoServiceImpl(videoRepo);

        // Controller factory
        this.controllerFactory = new ControllerFactory(
                studentService,
                teacherService,
                managerService,
                courseService,
                videoService,
                courseRepo,
                studentRepo,
                videoRepo,
                teacherRepo,
                scan
        );
    }

    public void start() throws IOException {
        while (running) {
            if (currentUser == null) {
                VisitorController visitorCtrl =
                        (VisitorController) controllerFactory.getController(null);
                boolean inVisitor = true;
                while (inVisitor) {
                    visitorCtrl.showMenu();
                    inVisitor = visitorCtrl.handleChoice(scan.nextLine().trim());
                }

                // Authentication (if visitor chose sign-up/log-in)
                currentUser = visitorCtrl.getAuthenticatedUser();
                if (currentUser == null) {
                    // Either visitor chose exit, or backed out
                    running = false;
                }
            } else {
                // Authenticated view
                UserController uc = controllerFactory.getController(currentUser);
                boolean stayLoggedIn = true;
                while (stayLoggedIn) {
                    uc.showMenu();
                    stayLoggedIn = uc.handleChoice(scan.nextLine().trim());
                }
                currentUser = null; // back to visitor
            }
        }
    }
}
