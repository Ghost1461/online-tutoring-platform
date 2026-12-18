package service;

import util.PasswordHasher;

import model.Course;
import model.Video;
import model.user.Student;
import model.user.Teacher;
import repository.CourseRepository;
import repository.StudentRepository;
import repository.TeacherRepository;
import repository.VideoRepository;
import util.IdGenerator;
import util.Validator;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

public class TeacherServiceImpl implements TeacherService {

    private final CourseRepository courseRepo;
    private final VideoRepository videoRepo;
    private final StudentRepository studentRepo;
    private final TeacherRepository repo;

    public TeacherServiceImpl(CourseRepository courseRepo,
                              VideoRepository videoRepo,
                              StudentRepository studentRepo,
                              TeacherRepository teacherRepo) {
        this.courseRepo   = courseRepo;
        this.videoRepo    = videoRepo;
        this.studentRepo  = studentRepo;
        this.repo  = teacherRepo;
    }

    @Override
    public Teacher signUp(String name, String surname, String phone,
                          String email,
                          String gender,
                          String password) throws IOException, UserAlreadyExistsException, ValidationException {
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
        Optional<Teacher> existing= repo.findByEmail(email);
        if (existing.isPresent()) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        String id= IdGenerator.generateTeacherId();
        Teacher t=new Teacher(id,name,surname,phone,email,gender,PasswordHasher.hash(password),null,0);
        repo.add(t);
        return t;
    }

    @Override
    public Teacher login(String email, String password) throws IOException, AuthenticationException {

            Optional<Teacher> opt = repo.findByEmail(email);
            if (opt.isEmpty() || !PasswordHasher.verify(password, opt.get().getPasswordHash())) {
                throw new AuthenticationException("Invalid email or password");
            }
            return opt.get();
    }
    @Override
    public void addCourse(String teacherId, String courseId) throws IOException {
        Teacher t = repo.findById(teacherId)
                .orElseThrow(() -> new IOException("Teacher not found"));
        t.addCourseId(courseId);
        repo.update(t);
    }

    @Override
    public List<String> getCourseIds(String teacherId) throws IOException {
        Teacher t = repo.findById(teacherId)
                .orElseThrow(() -> new IOException("Teacher not found"));
        return t.getCoursesId();
    }

    @Override
    public void deleteCourse(String teacherId, String courseId) throws IOException {
        // 1) Remove all videos belonging to this course
        List<Video> videos = videoRepo.findByCourseId(courseId);
        for (Video v : videos) {
            videoRepo.remove(v.getId());
        }

        // 2) Remove the course itself
        courseRepo.remove(courseId);

        // 3) Update every student: remove from cart & purchased
        for (Student s : studentRepo.findAll()) {
            boolean changed = false;
            if (s.getCart().remove(courseId))  changed = true;
            if (s.getPurchased().remove(courseId)) changed = true;
            if (changed) {
                studentRepo.update(s);
            }
        }

        // 4) Update the teacher’s own course list
        Teacher teacher = repo.findById(teacherId)
                .orElseThrow(() -> new IOException("Teacher not found: " + teacherId));
        if (teacher.getCoursesId().remove(courseId)) {
            teacher.setCoursesNum(teacher.getCoursesId().size());
            repo.update(teacher);
        }
    }
    @Override
    public void deleteVideo(String courseId, String videoId) throws IOException {
        // 1) Load the Video so we know its duration
        Video v = videoRepo.findById(videoId)
                .orElseThrow(() -> new IOException("Video not found: " + videoId));
        // 2) Remove the video from the CSV
        videoRepo.remove(videoId);

        // 3) Load the course
        Course c = courseRepo.findById(courseId)
                .orElseThrow(() -> new IOException("Course not found: " + courseId));

        // 4) Update its video count and total duration
        c.setVideosNum(c.getVideosNum() - 1);
        c.setDuration(c.getDuration() - v.getTime());

        // 5) Persist the changed course back to CSV
        courseRepo.update(c);
    }

}
