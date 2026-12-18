package service;

import model.Course;
import java.io.IOException;
import java.util.List;

/**
 * Business logic for managing courses.
 */
public interface CourseService {
    /**
     * Create a new course for a teacher, persist it, and return the object.
     */

    Course createCourse(String title,
                        String description,
                        double price,
                        String teacherId,
                        int videosNum,
                        int duration) throws IOException;

    /**
     * Find all courses created by a specific teacher.
     */
    List<Course> findByTeacher(String teacherId) throws IOException;

    /**
     * Get all courses in the catalog.
     */
    List<Course> findAll() throws IOException;

    void rateCourse(String courseId, double rating) throws IOException;

    Course getCourseById(String courseId) throws IOException;

    void deleteCourse(String courseId) throws IOException;

    List<Course> findPurchasedByStudent(String studentId) throws IOException;
    List<Course> searchCourses(String keyword) throws IOException;
}
