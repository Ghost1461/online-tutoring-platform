// src/repository/TxtCourseRepository.java
package repository;

import model.Course;
import java.io.*;
import java.nio.file.*;
import java.util.*;

public class TxtCourseRepository implements CourseRepository {
    private final Path path;
    private final Map<String, Course> courses = new HashMap<>();

    public TxtCourseRepository(String csvFilePath) throws IOException {
        this.path = Paths.get(csvFilePath);
        if (Files.notExists(path)) {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Files.write(path,
                    Collections.singletonList("id,title,description,price,teacherId,videosNum,duration,averageRating,ratingCount"),
                    StandardOpenOption.CREATE);
        }
        // Load existing courses
        try (BufferedReader br = Files.newBufferedReader(path)) {
             br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",", -1);
                if (f.length < 9) {
                    System.err.println("Skipping invalid course line: " + line);
                    continue;
                }
                Course c = new Course(
                        f[0],                                   // id
                        f[1],                                   // title
                        f[2],                                   // description
                        Double.parseDouble(f[3]),              // price
                        f[4],                                   // teacherId
                        Integer.parseInt(f[5]),                // videosNum
                        Integer.parseInt(f[6]),                // duration
                        Double.parseDouble(f[7]),              // averageRating
                        Integer.parseInt(f[8])                 // ratingCount
                );
                c.setId(f[0]);
                courses.put(c.getId(), c);
            }
        }
    }

    @Override
    public List<Course> findAll() {
        return new ArrayList<>(courses.values());
    }

    @Override
    public Optional<Course> findById(String id) {
        return Optional.ofNullable(courses.get(id));
    }

    @Override
    public List<Course> findByTitleContaining(String keyword) {
        String lk = keyword.toLowerCase();
        List<Course> results = new ArrayList<>();
        for (Course c : courses.values()) {
            if (c.getTitle().toLowerCase().contains(lk)) {
                results.add(c);
            }
        }
        return results;
    }

    public void add(Course course) throws IOException {
        if (courses.containsKey(course.getId())) {
            throw new IOException("Course already exists: " + course.getId());
        }
        courses.put(course.getId(), course);
        writeAll();
    }

    @Override
    public void update(Course course) throws IOException {
        if (!courses.containsKey(course.getId())) {
            throw new IOException("No such course: " + course.getId());
        }
        courses.put(course.getId(), course);
        writeAll();
    }

    @Override
    public void remove(String id) throws IOException {
        courses.remove(id);
        writeAll();
    }

    /**
     * Fetch multiple courses by their IDs in a single call.
     */
    @Override
    public List<Course> findByIds(List<String> ids) {
        List<Course> result = new ArrayList<>();
        for (String id : ids) {
            Course c = courses.get(id);
            if (c != null) {
                result.add(c);
            }
        }
        return result;
    }
    private void writeAll() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,title,description,price,teacherId,videosNum,duration,averageRating,ratingCount");
        for (Course c : courses.values()) {
            lines.add(String.join(",",
                    c.getId(),
                    c.getTitle(),
                    c.getDescription(),
                    String.valueOf(c.getPrice()),
                    c.getTeacherId(),
                    String.valueOf(c.getVideosNum()),
                    String.valueOf(c.getDuration()),
                    String.valueOf(c.getAverageRating()),
                    String.valueOf(c.getRatingCount())
            ));
        }
        Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING);
    }
    @Override
    public List<Course> findByKeyword(String keyword) throws IOException {
        String lk = keyword.toLowerCase();
        List<Course> result = new ArrayList<>();
        for (Course c : courses.values()) {
            if (c.getTitle().toLowerCase().contains(lk)
                    || c.getDescription().toLowerCase().contains(lk)) {
                result.add(c);
            }
        }
        return result;
    }

    @Override
    public List<Course> findByTeacher(String teacherId) throws IOException {
        List<Course> results = new ArrayList<>();
        for (Course c : courses.values()) {
            if (c.getTeacherId().equals(teacherId)) {
                results.add(c);
            }
        }
        return results;
    }
}
