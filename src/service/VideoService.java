package service;

import model.Video;
import java.io.IOException;
import java.util.List;

public interface VideoService {
    Video createVideo(String id,
                      String topic,
                      int time,
                      String description,
                      String url,
                      String courseId) throws IOException;

    List<Video> findByCourseId(String id) throws IOException;
}
