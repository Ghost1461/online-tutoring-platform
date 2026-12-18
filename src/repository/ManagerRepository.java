package repository;

import model.user.Manager;

import java.io.IOException;
import java.util.Optional;

public interface ManagerRepository {
    Optional<Manager> findByEmail(String email);

    Optional<Manager> findById(String id);

    void add(Manager manager) throws IOException;

    void remove(String id) throws IOException;
}
