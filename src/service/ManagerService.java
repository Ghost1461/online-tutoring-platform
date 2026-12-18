package service;

import model.user.Manager;
import java.io.IOException;

public interface ManagerService {
    Manager signUp(String name, String surname, String phone, String email, String gender, String password)
            throws IOException, UserAlreadyExistsException, ValidationException;
    Manager login(String email, String password)
            throws IOException, AuthenticationException;

    void deleteUser(String userId) throws IOException;

    Object viewUserInfo(String userId) throws IOException;

    void deleteCourse(String courseId) throws IOException;
}