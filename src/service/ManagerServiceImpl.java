package service;

import util.PasswordHasher;

import model.user.Manager;
import model.Course;
import model.Video;
import model.user.Student;
import model.user.Teacher;
import repository.*;
import util.IdGenerator;
import util.Validator;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class ManagerServiceImpl implements ManagerService {
    private final ManagerRepository managerRepo;
    private final StudentRepository studentRepo;
    private final TeacherRepository teacherRepo;
    private final CourseRepository courseRepo;
    final private VideoRepository videoRepo;

    public ManagerServiceImpl(ManagerRepository managerRepo,
                              StudentRepository studentRepo,
                              TeacherRepository teacherRepo,
                              CourseRepository courseRepo, VideoRepository videoRepo) {
        this.managerRepo = managerRepo;
        this.studentRepo = studentRepo;
        this.teacherRepo = teacherRepo;
        this.courseRepo = courseRepo;
        this.videoRepo = videoRepo;
    }

    @Override
    public Manager signUp(String name,
                          String surname,
                          String phoneNumber,
                          String email,
                          String gender,
                          String password)
            throws IOException, UserAlreadyExistsException,ValidationException {
        if (!Validator.isValidEmail(email)) {
            throw new ValidationException(
                    "Invalid email address. Must be one of: " +
                            "@gmail.com, @yahoo.com, @outlook.com, @hotmail.com, or @aol.com");
        }
        // 2) Validate password rules
        if (!Validator.isValidPassword(password)) {
            throw new ValidationException(
                    "Password must contain at least one letter and one number.");
        }
        // Check if email already in use
        if (managerRepo.findByEmail(email).isPresent()) {
            throw new UserAlreadyExistsException("Manager email already registered");
        }
        String id= IdGenerator.generateManagerId();
        Manager m = new Manager(id,name, surname, phoneNumber, email, gender, PasswordHasher.hash(password));
        managerRepo.add(m);
        return m;
    }

    @Override
    public Manager login(String email, String password)
            throws IOException, AuthenticationException {
        Optional<Manager> opt = managerRepo.findByEmail(email);
        if (opt.isEmpty() || !PasswordHasher.verify(password, opt.get().getPasswordHash())) {
            throw new AuthenticationException("Invalid manager credentials");
        }
        return opt.get();
    }

    @Override
    public void deleteUser(String userId) throws IOException {
        // 1) If it’s a student, just remove them
        if (studentRepo.findById(userId).isPresent()) {
            studentRepo.remove(userId);
            return;
        }

        // 2) If it’s a teacher, remove all their courses and then the teacher record
        if (teacherRepo.findById(userId).isPresent()) {
            // a) Find all courses taught by that teacher
            List<Course> courses = courseRepo.findByTeacher(userId);
            for (Course c : courses) {
                // b) Delegate to the same logic you use for manager deleteCourse:
                //    delete videos, course row, student references, and teacher’s own list
                deleteCourse(c.getId());
            }
            // c) Finally remove the teacher record itself
            teacherRepo.remove(userId);
            return;
        }

        // 3) If it’s a manager, just remove them
        if (managerRepo.findById(userId).isPresent()) {
            managerRepo.remove(userId);
            return;
        }

        throw new IOException("User not found: " + userId);
    }

    @Override
    public Object viewUserInfo(String userId) throws IOException {
        Optional<?> s = studentRepo.findById(userId);
        if (s.isPresent()) return s.get();
        Optional<?> t = teacherRepo.findById(userId);
        if (t.isPresent()) return t.get();
        Optional<Manager> m = managerRepo.findById(userId);
        if (m.isPresent()) return m.get();
        throw new IOException("User not found: " + userId);
    }

    @Override
    public void deleteCourse(String courseId) throws IOException {
        // 1) Find the course (to learn its teacher)
        Course course = courseRepo.findById(courseId)
                .orElseThrow(() -> new IOException("Course not found: " + courseId));

        // 2) Delete all videos for that course

        List<Video> videos = videoRepo.findByCourseId(courseId);
        for (Video v : videos) {
            videoRepo.remove(v.getId());
        }

        // 3) Remove the course itself
        courseRepo.remove(courseId);

        // 4) Remove references from every student
        for (Student s : studentRepo.findAll()) {
            boolean changed = false;
            if (s.getCart().remove(courseId))       changed = true;
            if (s.getPurchased().remove(courseId))  changed = true;
            if (changed) {
                studentRepo.update(s);
            }
        }

        // 5) Update the owning teacher’s record
        Teacher teacher = teacherRepo.findById(course.getTeacherId())
                .orElseThrow(() -> new IOException("Teacher not found: " + course.getTeacherId()));

        if (teacher.getCoursesId().remove(courseId)) {
            teacher.setCoursesNum(teacher.getCoursesId().size());
            teacherRepo.update(teacher);
        }
    }
}
