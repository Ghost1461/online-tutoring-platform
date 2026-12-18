package repository;


import model.user.Teacher;
import java.io.*;
import java.nio.file.*;
import java.util.*;

/**
 * TXT-backed implementation of TeacherRepository.
 */
public class TxtTeacherRepository implements TeacherRepository {
    private final Path path;
    private final Map<String, Teacher> teachers = new HashMap<>();

    public TxtTeacherRepository(String csvFilePath) throws IOException {
        this.path = Paths.get(csvFilePath);
        if (Files.notExists(path)) {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            // header: id,name,surname,phone,email,gender,passwordHash
            Files.write(path,
                    Collections.singletonList("id,name,surname,phone,email,gender,passwordHash,coursesId,coursesNum"),
                    StandardOpenOption.CREATE
            );
        }
        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",", -1);
                if (f.length < 9) continue;  // invalid
                List<String> courses = f[7].isEmpty() ? new ArrayList<>()
                        : new ArrayList<>(Arrays.asList(f[7].split("/")));
                int num;
                try {
                    num = Integer.parseInt(f[8]);
                } catch (NumberFormatException e) {
                    num = courses.size();
                }
                Teacher t = new Teacher(
                        f[0],
                        f[1], // name
                        f[2], // surname
                        f[3], // phone
                        f[4], // email
                        f[5], // gender
                        f[6],  // passwordHash
                        courses,
                        num

                );
                t.setId(f[0]);
                teachers.put(t.getId(), t);
            }
        }
    }

    @Override
    public Optional<Teacher> findByEmail(String email) throws IOException {
        return teachers.values().stream()
                .filter(t -> t.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<Teacher> findById(String id) {
        return Optional.ofNullable(teachers.get(id));
    }

    @Override
    public void add(Teacher teacher) throws IOException {
        if (findByEmail(teacher.getEmail()).isPresent()) {
            throw new IOException("Teacher already exists");
        }
        teachers.put(teacher.getId(), teacher);
        writeAll();
    }

    @Override
    public void update(Teacher teacher) throws IOException {
        teachers.put(teacher.getId(), teacher);
        writeAll();
    }

    @Override
    public void remove(String id) throws IOException {
        List<String> lines = Files.readAllLines(path);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.TRUNCATE_EXISTING)) {
            writer.write(lines.get(0)); writer.newLine();
            for (int i = 1; i < lines.size(); i++) {
                String line = lines.get(i);
                if (!line.startsWith(id + ",")) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        }
        teachers.remove(id);
    }
    private void writeAll() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("TeacherID,name,surname,phone,email,gender,passwordHash,coursesId,coursesNum");
        for (Teacher t : teachers.values()) {
            String cids = String.join("/", t.getCoursesId());
            lines.add(String.join(",",
                    t.getId(), t.getName(), t.getSurname(), t.getPhoneNumber(),
                    t.getEmail(), t.getGender(), t.getPasswordHash(),
                    cids, String.valueOf(t.getCoursesNum())
            ));
        }
        Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING);
    }
    @Override
    public List<Teacher> findAll() {
        return new ArrayList<>(teachers.values());
    }
}
