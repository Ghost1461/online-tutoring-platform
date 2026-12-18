package repository;

import model.Video;
import java.io.IOException;
import java.util.List;
import java.util.Optional;

public interface VideoRepository {
    void add(Video video) throws IOException;
    Optional<Video> findById(String id) throws IOException;
    List<Video> findAll() throws IOException;
    List<Video> findByCourseId(String courseId) throws IOException;
    void update(Video video) throws IOException;
    void remove(String id) throws IOException;
}
