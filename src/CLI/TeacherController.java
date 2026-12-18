package CLI;

import model.user.Teacher;
import repository.CourseRepository;
import service.*;
import model.Course;
import model.Video;
import util.IdGenerator;

import java.io.IOException;
import java.util.List;
import java.util.Scanner;

public class TeacherController implements UserController {
    private final Teacher currentUser;
    private final CourseService courseService;
    private final VideoService videoService;
    private final TeacherService teacherService;
    private final StudentService studentService;
    private final  CourseRepository courserepo;
    private final Scanner scan;

    public TeacherController(Teacher currentUser,
                             CourseService courseService,
                             VideoService videoService,
                             TeacherService teacherService, StudentService studentService,
                             CourseRepository courserepo, Scanner scan) {
        this.scan = scan;
        this.currentUser = currentUser;
        this.courseService = courseService;
        this.videoService = videoService;
        this.teacherService = teacherService;
        this.studentService = studentService;
        this.courserepo = courserepo;

    }

    @Override
    public void showMenu() {
        System.out.printf("\n-- Teacher Menu (%s %s) --\n",
                currentUser.getName(), currentUser.getSurname());
        System.out.println("1) Create a new course with videos");
        System.out.println("2) List my courses");
        System.out.println("3) Remove course");
        System.out.println("4) Remove Video");
        System.out.println("5) add video to existing course");
        System.out.println("0) Log out");
        System.out.print("Choose an option: ");
    }

    @Override
    public boolean handleChoice(String choice) throws IOException {
        switch (choice) {
            case "1": createCourseWithVideos(); return true;
            case "2": listMyCourses();            return true;
            case "3": removeCourse(); return true;
            case "4": removeVideo(); return true;
            case "5":addVideoToCourse(); return true;
            case "0": return false;
            default:
                System.out.println("Invalid option.");
                return true;
        }
    }

    private void createCourseWithVideos() throws IOException {
        System.out.print("Course title: ");
        String title = scan.nextLine().trim();
        System.out.print("Description: ");
        String desc  = scan.nextLine().trim();
        System.out.print("Price: ");
        double price;
        try {
            price = Double.parseDouble(scan.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid price.");
            return;
        }

        int totalDuration = 0;
        System.out.print("How many videos? ");
        int count;

        try {
            count = Integer.parseInt(scan.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }
        if (!Double.isFinite(price) || price < 0 || count < 0) { System.out.println("Invalid price or video count."); return; }
        Course c = courseService.createCourse(title, desc, price, currentUser.getId(),count,totalDuration);
        teacherService.addCourse(currentUser.getId(), c.getId());
        for (int i = 1; i <= count; i++) {
            System.out.printf("Video %d topic: ", i);
            String topic = scan.nextLine().trim();
            System.out.printf("Video %d time (min): ", i);
            int time;
            try {
                time = Integer.parseInt(scan.nextLine().trim());
                totalDuration=totalDuration+time;
                c.setDuration(totalDuration);
                c.setVideosNum(count);
            } catch (NumberFormatException e) {
                System.out.println("Invalid time.");
                courserepo.update(c);
                return;
            }
            System.out.printf("Video %d Description: ", i);
            String vdesc = scan.nextLine().trim();
            System.out.printf("Video %d URL: ", i);
            String vurl  = scan.nextLine().trim();

            String vid= IdGenerator.generateVideoId();
            Video v = videoService.createVideo(vid,topic, time, vdesc, vurl, c.getId());
            c.addVideo(v.getId());
        }
        c.setDuration(totalDuration);
        c.setVideosNum(count);
        courserepo.update(c);
        teacherService.addCourse(currentUser.getId(), c.getId());
        System.out.println("Course and videos created successfully: " + c.getId());
    }

    private void listMyCourses() throws IOException {
        List<Course> list = courseService.findByTeacher(currentUser.getId());
        if (list.isEmpty()) {
            System.out.println("You have not created any courses yet.");
        } else {
            System.out.println("Your courses:");
            list.forEach(c -> System.out.printf("%s) %s - $%.2f%n", c.getId(), c.getTitle(), c.getPrice()));
        }
    }
    private void listVideos() throws IOException {
        // Fetch all courses created by this teacher
        List<Course> courses = courseService.findByTeacher(currentUser.getId());
        if (courses.isEmpty()) {
            System.out.println("You have not created any courses yet.");
            return;
        }

        // For each course, list its videos
        for (Course course : courses) {
            System.out.printf("\nCourse %s: %s%n", course.getId(), course.getTitle());

            // Retrieve videos for this course
            List<Video> videos = videoService.findByCourseId(course.getId());
            if (videos.isEmpty()) {
                System.out.println("  (No videos uploaded yet.)");
            } else {
                for (Video v : videos) {
                    System.out.printf(
                            "  Video %s: %s — %d sec — %s%n",
                            v.getId(),
                            v.getTopic(),
                            v.getTime(),
                            v.getUrl()
                    );
                }
            }
        }
    }

    private void removeCourse() throws IOException {

        listMyCourses();
        System.out.println("enter course Id you want to delete");
        String id=scan.nextLine().trim().toUpperCase();

        teacherService.deleteCourse(currentUser.getId(),id);

        System.out.println("Deleted course "+id+" and its video(s).");


    }
    private void removeVideo() throws IOException {
        System.out.println("Your Courses and videos");
        listVideos();
        System.out.println("enter course ID of related video you want to delete");
        String cid=scan.nextLine().trim().toUpperCase();
        System.out.println("choose a video ID to remove");
        String id=scan.nextLine().trim().toUpperCase();
        teacherService.deleteVideo(cid,id);
    }
    private void addVideoToCourse() throws IOException {
        // 1) List the teacher’s courses
        List<Course> courses = courseService.findByTeacher(currentUser.getId());
        if (courses.isEmpty()) {
            System.out.println("You have no courses to add videos to.");
            return;
        }
        System.out.println("Your courses:");
        for (Course c : courses) {
            System.out.printf("  %s) %s%n", c.getId(), c.getTitle());
        }

        // 2) Choose a course
        System.out.print("Enter course ID to add a video to (or 0 to cancel): ");
        String courseId = scan.nextLine().trim().toUpperCase();
        if ("0".equals(courseId)) {
            System.out.println("Cancelled.");
            return;
        }
        // Verify it belongs to this teacher
        boolean owns = courses.stream()
                .anyMatch(c -> c.getId().equals(courseId));
        if (!owns) {
            System.out.println("Error: You don’t own a course with that ID.");
            return;
        }
        Course course = courseService.getCourseById(courseId);
        System.out.print("how many videos you want to add: ");
        int a;
        try {
            a = Integer.parseInt(scan.nextLine().trim());
        } catch (NumberFormatException e) {
            System.out.println("Invalid number.");
            return;
        }
        for(int i=1; i<=a;i++){
            System.out.printf("Video %d topic: ", i);
            String topic = scan.nextLine().trim();
            System.out.printf("Video %d time (min): ", i);
            int time;
            try {
                time = Integer.parseInt(scan.nextLine().trim());
                int totaltime=course.getDuration();
                totaltime=totaltime+time;
                course.setDuration(totaltime);

                if (time <= 0) throw new NumberFormatException();
            } catch (NumberFormatException e) {
                System.out.println("Invalid duration.");
                return;
            }

            System.out.print("Description: ");
            String desc = scan.nextLine().trim();

            System.out.print("URL: ");
            String url = scan.nextLine().trim();

            // 4) Create & persist the video
            String videoId = IdGenerator.generateVideoId();
            Video v = videoService.createVideo(videoId, topic, time, desc, url, courseId);
            course.setVideosNum(course.getVideosNum()+i);
            course.addVideo(v.getId());

        }

        System.out.println("video(s) added successfully");
        courserepo.update(course);

    }

}
