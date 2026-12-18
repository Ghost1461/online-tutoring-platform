package service;

import model.Course;
import model.Video;
import repository.VideoRepository;
import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class VideoServiceImpl implements VideoService {
    private final VideoRepository repo;
    private final Map<String, Video> videos = new HashMap<>();
    public VideoServiceImpl(VideoRepository repo) {
        this.repo = repo;
    }

    @Override
    public Video createVideo(String id,String topic, int time, String description, String url, String courseId) throws IOException {
        Video v = new Video(id,topic, time, description, url, courseId);
        repo.add(v);
        return v;
    }

    public List<Video> findByCourseId(String courseId) throws IOException {
        // fetch every video, then only keep the ones for this course
        return repo.findAll().stream()
                .filter(v -> v.getCourseId().equals(courseId))
                .collect(Collectors.toList());
    }


}
