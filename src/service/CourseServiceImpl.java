package service;

import model.Course;
import model.user.Student;
import repository.CourseRepository;
import repository.StudentRepository;
import util.IdGenerator;

import java.io.IOException;
import java.util.List;
import java.util.stream.Collectors;

/**
 * Implementation of CourseService using a CourseRepository.
 */
public class CourseServiceImpl implements CourseService {
    private final CourseRepository repo;
    private final StudentRepository studentRepo;

    public CourseServiceImpl(CourseRepository repo, StudentRepository studentRepository) {
        this.repo = repo;
        this.studentRepo = studentRepository;
    }

    @Override
    public Course createCourse(String title,
                               String description,
                               double price,
                               String teacherId,
                               int videosNum,
                               int duration) throws IOException {
        // generate a Course ID with prefix "C"
        String id = IdGenerator.generateCourseId();

        // create a new Course with initial rating = 0 and count = 0
        Course c = new Course(
                id,
                title,
                description,
                price,
                teacherId,
                videosNum,
                duration,
                0.0,   // averageRating
                0      // ratingCount
        );
        repo.add(c);
        return c;
    }

    @Override
    public List<Course> findByTeacher(String teacherId) throws IOException {
        // find all and filter by teacherId
        return repo.findAll().stream()
                .filter(c -> c.getTeacherId().equals(teacherId))
                .collect(Collectors.toList());
    }

    @Override
    public List<Course> findAll() throws IOException {
        return repo.findAll();
    }

    @Override
    public void rateCourse(String courseId, double rating) throws IOException {
        Course c = repo.findById(courseId)
                .orElseThrow(() -> new IOException("Course not found: " + courseId));
        c.addRating(rating);
        repo.update(c);
    }

    @Override
    public Course getCourseById(String courseId) throws IOException {
        return repo.findById(courseId)
                .orElseThrow(() -> new IOException("Course not found: " + courseId));
    }

    @Override
    public void deleteCourse(String courseId) throws IOException {
        repo.remove(courseId);
    }
    @Override
    public List<Course> findPurchasedByStudent(String studentId) throws IOException {
        Student s = studentRepo.findById(studentId)
                .orElseThrow(() -> new IOException("Student not found"));
        // s.getPurchased() is a List<String> of course IDs
        return repo.findByIds(s.getPurchased());
    }
    @Override
    public List<Course> searchCourses(String keyword) throws IOException {
        if (keyword == null || keyword.isBlank()) {
            return repo.findAll();
        }
        return repo.findByKeyword(keyword);
    }
}
