package model;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class Course {
    private String id;
    private String title;
    private String description;
    private double price;
    private String teacherId;
    private List<String> videoIds = new ArrayList<>();
    private int videosNum;
    private int duration;
    private double averageRating;   // new
    private int ratingCount;

    public Course(String id,String title, String description, double price,
                  String teacherId,
                  int videosNum,
                  int duration,
                  double averageRating,
                  int ratingCount) {
        this.id=id;
        this.title = title;
        this.description = description;
        this.price = price;
        this.teacherId = teacherId;
        this.videosNum = videosNum;
        this.duration = duration;
        this.averageRating = averageRating;
        this.ratingCount = ratingCount;
    }

    public String getId() {
        return id;
    }
    /**
     * Setter for loading existing data from CSV
     */
    public void setId(String id) {
        this.id = id;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public double getPrice() { return price; }
    public void setPrice(double price) { this.price = price; }

    public String getTeacherId() { return teacherId; }

    public List<String> getVideoIds() { return videoIds; }
    public void addVideo(String videoId) { this.videoIds.add(videoId); }
    public double getAverageRating() {
        return averageRating;
    }
    public int getRatingCount() {
        return ratingCount;
    }

    public int getVideosNum() {
        return videosNum;
    }

    public void setVideosNum(int videosNum) {
        this.videosNum = videosNum;
    }

    public int getDuration() {
        return duration;
    }

    public void setDuration(int duration) {
        this.duration = duration;
    }

    public void addRating(double rating) {
        double total = this.averageRating * this.ratingCount;
        total += rating;
        this.ratingCount++;
        this.averageRating = total / this.ratingCount;
    }

}