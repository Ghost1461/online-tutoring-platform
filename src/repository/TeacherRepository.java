package repository;

import model.user.Teacher;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Teacher persistence.
 */
public interface TeacherRepository {
    Optional<Teacher> findByEmail(String email) throws IOException;
    Optional<Teacher> findById(String id);
    void add(Teacher teacher) throws IOException;

    void update(Teacher teacher) throws IOException;

    void remove(String userId) throws IOException;

    List<Teacher> findAll();
}
