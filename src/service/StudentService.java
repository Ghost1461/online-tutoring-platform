package service;

import model.user.Student;

import java.io.IOException;

/**
 * Service interface for Student operations.
 */
public interface StudentService {
    /**
     * Signs up a new student. Throws if email already registered.
     */
    Student signUp(String name,
                   String surname,
                   String phoneNumber,
                   String email,
                   String gender,
                   String password)
            throws IOException, UserAlreadyExistsException, ValidationException;

    /**
     * Logs in an existing student. Throws if credentials are invalid.
     */
    Student login(String email, String password)
            throws IOException, AuthenticationException;
    void updateBankInfo(String studentId, String bankInfo) throws IOException;

    void addCourseToCart(String studentId, String courseId) throws IOException;

    void purchaseCourse(String studentId, String courseId) throws IOException;

    void deleteCourse(String courseId) throws IOException;
}
