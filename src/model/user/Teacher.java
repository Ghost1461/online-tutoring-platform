package model.user;

import java.util.ArrayList;
import java.util.List;

public class Teacher extends User {
    private List<String> coursesId=new ArrayList<>();
    private int coursesnum;
    public Teacher(String id,
                   String name,
                   String surname,
                   String phoneNumber,
                   String email,
                   String gender,
                   String passwordHash,
                   List<String> coursesId,
                   int coursesnum) {
        super(id,name, surname, phoneNumber, email, gender, passwordHash);
        this.coursesId= coursesId!=null ? coursesId : new ArrayList<>();
        this.coursesnum= coursesId!=null ? coursesId.size() : 0;
    }

    public List<String> getCoursesId() {
        return coursesId;
    }


    public int getCoursesNum() {
        return coursesnum;
    }

    public void setCoursesNum(int coursesnum) {
        this.coursesnum = coursesnum;
    }

    @Override
    public Role getRole() {
        return Role.TEACHER;
    }

    public void addCourseId(String courseId) {
        if (!coursesId.contains(courseId)) {
            coursesId.add(courseId);
            coursesnum = coursesId.size();
        }
    }

    public void setCoursesId(List<String> coursesId) {
        this.coursesId = coursesId;
        this.coursesnum = coursesId != null ? coursesId.size() : 0;
    }
}