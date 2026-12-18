// src/service/StudentServiceImpl.java
package service;

import util.PasswordHasher;

import model.user.Student;
import repository.StudentRepository;
import util.IdGenerator;
import util.Validator;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

/**
 * Concrete implementation of StudentService, handling signup, login,
 * bank updates, cart management, and purchase operations.
 */
public class StudentServiceImpl implements StudentService  {
    private final StudentRepository repo;


    public StudentServiceImpl(StudentRepository repo) {
        this.repo = repo;

    }
    @Override
    public Student signUp(String name,
                          String surname,
                          String phoneNumber,
                          String email,
                          String gender,
                          String password)
            throws IOException, UserAlreadyExistsException ,ValidationException {
        // 1) Validate email format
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
        // 3) Check uniqueness
        Optional<Student> existing = repo.findByEmail(email);
        if (existing.isPresent()) {
            throw new UserAlreadyExistsException("Email already registered");
        }
        // 4) All good—create & persist
        String id = IdGenerator.generateStudentId();
        Student s = new Student(
                id, name, surname, phoneNumber, email, gender, PasswordHasher.hash(password),
                /*bankInfo*/"", /*cart*/null, /*purchased*/null
        );
        repo.add(s);
        return s;
    }

    @Override
    public Student login(String email, String password)
            throws IOException, AuthenticationException {
        Optional<Student> opt = repo.findByEmail(email);
        if (opt.isEmpty() || !PasswordHasher.verify(password, opt.get().getPasswordHash())) {
            throw new AuthenticationException("Invalid email or password");
        }
        return opt.get();
    }

    @Override
    public void updateBankInfo(String studentId, String bankInfo) throws IOException {
        Student s = repo.findById(studentId).orElseThrow();
        s.setBankInfo(bankInfo);
        repo.update(s);
    }

    @Override
    public void addCourseToCart(String studentId, String courseId) throws IOException {
        Student s = repo.findById(studentId)
                .orElseThrow(() -> new IOException("Student not found"));
        if (!s.addToCart(courseId)) {
            throw new IOException("Course already in cart or purchased");
        }
        repo.update(s);
    }

    @Override
    public void purchaseCourse(String studentId, String courseId) throws IOException {
        Student s = repo.findById(studentId).orElseThrow();
        if (!s.removeFromCart(courseId)) {
            throw new IllegalArgumentException("Course not in cart: " + courseId);
        }
        s.getPurchased().add(courseId);
        repo.update(s);
    }
    @Override
    public void deleteCourse(String courseId) throws IOException {

        // 3) Purge from each student’s cart/purchased lists
        List<Student> all = repo.findAll();
        for (Student s : all) {
            boolean changed = false;

            if (s.getCart().removeIf(item -> item.getCourseId().equals(courseId))) {
                changed = true;
            }
            if (s.getPurchased().remove(courseId)) {
                changed = true;
            }

            if (changed) {
                repo.update(s);
            }
        }
    }
}
