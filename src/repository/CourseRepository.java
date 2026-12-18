package repository;
import model.Course;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface CourseRepository {
    void add(Course course) throws IOException;
    Optional<Course> findById(String id) throws IOException;
    List<Course> findAll() throws IOException;
    List<Course> findByTitleContaining(String keyword) throws IOException;
    void update(Course course) throws IOException;
    void remove(String id) throws IOException;

    List<Course> findByIds(List<String> purchased);
    List<Course> findByKeyword(String keyword) throws IOException;

    List<Course> findByTeacher(String userId) throws IOException;
}
