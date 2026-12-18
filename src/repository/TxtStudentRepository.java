package repository;

import model.CartItem;
import model.user.Student;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Collectors;

public class TxtStudentRepository implements StudentRepository {
    private final Path path;
    private final Map<String, Student> students = new HashMap<>();

    public TxtStudentRepository(String csvFilePath) throws IOException {
        this.path = Paths.get(csvFilePath);
        if (Files.notExists(path)) {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Files.write(path,
                    Collections.singletonList(
                            "id,name,surname,phone,email,gender,passwordHash,bankInfo,cart,purchased"),
                    StandardOpenOption.CREATE
            );
        }
        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] f = line.split(",", -1);
                if (f.length < 10) {
                    System.err.println("Skipping invalid student CSV line: " + line);
                    continue;
                }
                List<CartItem> cartList = f[8].isEmpty()
                        ? new ArrayList<>()
                        : Arrays.stream(f[8].split("/"))
                        .map(CartItem::new)
                        .collect(Collectors.toList());
                List<String> purchasedList = f[9].isEmpty() ? new ArrayList<>()
                        : new ArrayList<>(Arrays.asList(f[9].split("/")));
                Student s = new Student(
                       f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], cartList, purchasedList
                );
                s.setId(f[0]);
                students.put(s.getId(), s);
            }
        }
    }

    @Override
    public Optional<Student> findByEmail(String email) {
        return students.values().stream()
                .filter(s -> s.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<Student> findById(String id) {
        return Optional.ofNullable(students.get(id));
    }

    @Override
    public void add(Student student) throws IOException {
        if (findByEmail(student.getEmail()).isPresent()) {
            throw new IOException("Student already exists");
        }
        students.put(student.getId(), student);
        writeAll();
    }

    @Override
    public void update(Student student) throws IOException {
        students.put(student.getId(), student);
        writeAll();
    }

    @Override
    public void remove(String id) throws IOException {
        List<String> lines = Files.readAllLines(path);
        try (BufferedWriter writer = Files.newBufferedWriter(path, StandardOpenOption.TRUNCATE_EXISTING)) {
            for (String line : lines) {
                if (!line.startsWith(id + ",")) {
                    writer.write(line);
                    writer.newLine();
                }
            }
        }
        students.remove(id);
    }

    @Override
    public List<Student> findAll() {
        return new ArrayList<>(students.values());
    }

    private void writeAll() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("id,name,surname,phone,email,gender,passwordHash,bankInfo,cart,purchased");
        for (Student s : students.values()) {
            String cartField = s.getCart().stream()
                    .map(CartItem::getCourseId)
                    .collect(Collectors.joining("/"));
            String purchasedField = String.join("/", s.getPurchased());
            lines.add(String.join(",",
                    s.getId(),
                    s.getName(),
                    s.getSurname(),
                    s.getPhoneNumber(),
                    s.getEmail(),
                    s.getGender(),
                    s.getPasswordHash(),
                    s.getBankInfo(),
                    cartField,
                    purchasedField
            ));
        }
        Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING);
    }
}