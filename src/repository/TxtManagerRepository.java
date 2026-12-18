package repository;

import model.user.Manager;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.*;

public class TxtManagerRepository implements ManagerRepository {
    private final Path path;
    private final Map<String, Manager> managers = new HashMap<>();
    public TxtManagerRepository(String managerCsv) throws IOException {
        this.path = Paths.get(managerCsv);
        if (Files.notExists(path)) {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Files.write(path,
                    Collections.singletonList("ManagerID,name,surname,phone,email,gender,password"),
                    StandardOpenOption.CREATE
            );
        }
        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.isBlank()) continue;
                String[] f = line.split(",", -1);
                if (f.length < 7) continue;
                Manager m = new Manager(
                        f[0], f[1], f[2], f[3], f[4], f[5], f[6]
                );
                managers.put(m.getId(), m);
            }
        }

    }
    @Override
    public Optional<Manager> findByEmail(String email) {
        return managers.values().stream()
                .filter(m -> m.getEmail().equalsIgnoreCase(email))
                .findFirst();
    }

    @Override
    public Optional<Manager> findById(String id) {
        return Optional.ofNullable(managers.get(id));
    }

    @Override
    public void add(Manager manager) throws IOException {
        if (findByEmail(manager.getEmail()).isPresent()) {
            throw new IOException("Manager already exists");
        }
        managers.put(manager.getId(), manager);
        String line = String.join(",",
                manager.getId(),
                manager.getName(),
                manager.getSurname(),
                manager.getPhoneNumber(),
                manager.getEmail(),
                manager.getGender(),
                manager.getPasswordHash()
        );
        Files.write(path,
                Collections.singletonList(line),
                StandardOpenOption.APPEND
        );
    }

    @Override
    public void remove(String id) throws IOException {
        List<String> all = Files.readAllLines(path);
        try (BufferedWriter w = Files.newBufferedWriter(path, StandardOpenOption.TRUNCATE_EXISTING)) {
            w.write(all.get(0)); w.newLine();
            for (int i = 1; i < all.size(); i++) {
                String l = all.get(i);
                if (!l.startsWith(id + ",")) {
                    w.write(l);
                    w.newLine();
                }
            }
        }
        managers.remove(id);
    }
}
