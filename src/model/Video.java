package model;

/**
 * Represents a video belonging to a course.
 */
public class Video {
    private String id;
    private String topic;
    private int time;
    private String description;
    private String url;
    private String courseId;

    public Video(String id,String topic, int time, String description, String url, String courseId) {
        this.id = id;
        this.topic = topic;
        this.time = time;
        this.description = description;
        this.url = url;
        this.courseId = courseId;
    }

    public String getId() { return id; }

    public void setId(String id) { this.id = id; }

    public String getTopic() { return topic; }
    public void setTopic(String topic) { this.topic = topic; }

    public int getTime() { return time; }
    public void setTime(int time) { this.time = time; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }

    public String getCourseId() { return courseId; }

    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

}