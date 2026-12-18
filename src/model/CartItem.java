package model;

public class CartItem {
    private String courseId;

    public CartItem(String courseId) {
        this.courseId = courseId;
    }

    public String getCourseId() {
        return courseId;
    }
    public void setCourseId(String courseId) {
        this.courseId = courseId;
    }

    @Override
    public String toString() {
        return courseId;
    }
}
