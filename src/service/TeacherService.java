package service;

import model.user.Teacher;
import java.io.IOException;
import java.util.List;

public interface TeacherService {
    Teacher signUp(String name, String surname, String phone, String email, String gender, String password)
            throws IOException, UserAlreadyExistsException, ValidationException;
    Teacher login(String email, String password)
            throws IOException, AuthenticationException;
    void addCourse(String teacherId, String courseId) throws IOException;
    List<String> getCourseIds(String teacherId) throws IOException;

    void deleteCourse(String teacherId, String courseId) throws IOException;
    void deleteVideo(String courseId, String VideoID) throws IOException;
}
