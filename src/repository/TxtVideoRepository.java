package repository;

import model.Video;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class TxtVideoRepository implements VideoRepository {
    private final Path path;
    private final Map<String, Video> videos = new HashMap<>();

    public TxtVideoRepository(String csvFilePath) throws IOException {
        this.path = Paths.get(csvFilePath);
        // 1) Ensure file exists with correct header
        if (Files.notExists(path)) {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            Files.write(path,
                    Collections.singletonList(
                            "VideoID,topic,time,description,url,courseId"
                    ),
                    StandardOpenOption.CREATE
            );
        }

        // 2) Load existing videos
        try (BufferedReader br = Files.newBufferedReader(path)) {
            br.readLine(); // skip header
            String line;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] f = line.split(",", -1);
                if (f.length < 6) {
                    System.err.println("Skipping invalid video line: " + line);
                    continue;
                }
                Video v = new Video(
                        f[0],               // VideoID
                        f[1],               // topic
                        Integer.parseInt(f[2]), // time in minutes
                        f[3],               // description
                        f[4],               // url
                        f[5]                // courseId
                );
                v.setCourseId(f[5]);
                v.setId(f[0]);
                videos.put(v.getId(), v);
            }
        }
    }

    @Override
    public void add(Video video) throws IOException {
        if (videos.containsKey(video.getId())) {
            throw new IOException("Video already exists: " + video.getId());
        }
        videos.put(video.getId(), video);
        writeAll();
    }

    @Override
    public Optional<Video> findById(String id) {
        return Optional.ofNullable(videos.get(id));
    }

    @Override
    public List<Video> findByCourseId(String courseId) {
        List<Video> result = new ArrayList<>();
        for (Video v : videos.values()) {
            if (v.getCourseId().equals(courseId)) {
                result.add(v);
            }
        }
        return result;
    }

    @Override
    public void update(Video video) throws IOException {
        if (!videos.containsKey(video.getId())) {
            throw new IOException("No such video: " + video.getId());
        }
        videos.put(video.getId(), video);
        writeAll();
    }

    @Override
    public void remove(String id) throws IOException {
        if (videos.remove(id) == null) {
            throw new IOException("No such video: " + id);
        }
        writeAll();
    }

    @Override
    public List<Video> findAll() {
        return new ArrayList<>(videos.values());
    }

    /** Rewrite entire CSV from the in-memory map */
    private void writeAll() throws IOException {
        List<String> lines = new ArrayList<>();
        lines.add("VideoID,topic,time,description,url,courseId");
        for (Video v : videos.values()) {
            lines.add(String.join(",",
                    v.getId(),
                    v.getTopic(),
                    String.valueOf(v.getTime()),
                    v.getDescription(),
                    v.getUrl(),
                    v.getCourseId()
            ));
        }
        Files.write(path, lines, StandardOpenOption.TRUNCATE_EXISTING);
    }
}
