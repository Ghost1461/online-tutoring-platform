package util;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.stream.Stream;

/**
 * Generates unique IDs for each entity type with a prefix:
 * Students: S00001, S00002, ...
 * Teachers: T00001, T00002, ...
 * Courses: C00001, C00002, ...
 * Managers: M00001, M00002, ...
 * Videos: V00001, V00002, ...
 *
 * On class load, initializes each counter by counting the existing
 * data rows (excluding header) in the corresponding CSV file.
 */
public class IdGenerator {
    private static int studentCounter;
    private static int teacherCounter;
    private static int courseCounter;
    private static int managerCounter;
    private static int videoCounter;

    private static final Path STUDENT_CSV = Paths.get("runtime-data/StudentInfo.csv");
    private static final Path TEACHER_CSV = Paths.get("runtime-data/TeachersInfo.csv");
    private static final Path COURSE_CSV  = Paths.get("runtime-data/Courses.csv");
    private static final Path MANAGER_CSV = Paths.get("runtime-data/ManagerInfo.csv");
    private static final Path VIDEO_CSV   = Paths.get("runtime-data/Videos.csv");

    static {
        studentCounter = findMaxSuffix(STUDENT_CSV, 'S');
        teacherCounter = findMaxSuffix(TEACHER_CSV, 'T');
        courseCounter  = findMaxSuffix(COURSE_CSV,  'C');
        managerCounter = findMaxSuffix(MANAGER_CSV, 'M');
        videoCounter   = findMaxSuffix(VIDEO_CSV,   'V');
    }

    /**
     * Scans the given CSV and returns the maximum numeric suffix found
     * for IDs starting with the given prefix.  Returns 0 if file missing
     * or no valid IDs found.
     */
    private static int findMaxSuffix(Path csv, char prefix) {
        if (!Files.exists(csv)) return 0;
        try (Stream<String> lines = Files.lines(csv).skip(1)) {
            return lines
                    .map(line -> line.split(",", -1)[0])      // first field = ID
                    .filter(id -> id.length()>1 && id.charAt(0)==prefix)
                    .mapToInt(id -> {
                        try {
                            return Integer.parseInt(id.substring(1));
                        } catch (NumberFormatException e) {
                            return 0;
                        }
                    })
                    .max()
                    .orElse(0);
        } catch (IOException e) {
            // on error, assume no existing IDs
            return 0;
        }
    }
    public static synchronized String generateStudentId() {
        studentCounter++;
        return String.format("S%05d", studentCounter);
    }

    public static synchronized String generateTeacherId() {
        teacherCounter++;
        return String.format("T%05d", teacherCounter);
    }

    public static synchronized String generateCourseId() {
        courseCounter++;
        return String.format("C%05d", courseCounter);
    }

    public static synchronized String generateManagerId() {
        managerCounter++;
        return String.format("M%05d", managerCounter);
    }

    public static synchronized String generateVideoId() {
        videoCounter++;
        return String.format("V%05d", videoCounter);
    }
}
