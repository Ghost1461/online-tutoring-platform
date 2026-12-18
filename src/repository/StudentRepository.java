package repository;

import model.user.Student;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Repository interface for Student persistence.
 */
public interface StudentRepository {
    Optional<Student> findByEmail(String email) throws IOException;
    Optional<Student> findById(String id);
    void add(Student student) throws IOException;
    void update(Student student) throws IOException;

    void remove(String userId) throws IOException;

    List<Student> findAll();
}