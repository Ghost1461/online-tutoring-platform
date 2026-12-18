package CLI;

import model.CartItem;
import model.user.Student;
import repository.TxtVideoRepository;
import service.CourseService;
import service.StudentService;
import repository.TxtCourseRepository;
import model.Course;
import model.Video;
import java.util.stream.Collectors;

import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.HashSet;

public class StudentController implements UserController {
    private final Student currentUser;
    private final StudentService studentService;
    private final TxtCourseRepository courseRepo;
    private final CourseService courseService;
    private final TxtVideoRepository videoRepository;
    private final Set<String> watchedCourses = new HashSet<>();
    private final Scanner scan;

    public StudentController(Student currentUser,
                             StudentService studentService,
                             TxtCourseRepository courseRepo, CourseService courseService,
                             TxtVideoRepository videoRepository, Scanner scan) {
        this.scan = scan;
        this.currentUser = currentUser;
        this.studentService = studentService;
        this.courseRepo = courseRepo;
        this.courseService = courseService;
        this.videoRepository = videoRepository;

    }

    @Override
    public void showMenu() {
        System.out.printf("\n-- Student Menu (%s %s) --\n", currentUser.getName(), currentUser.getSurname());
        System.out.println("1) Search & add to cart");
        System.out.println("2) View cart & purchase");
        System.out.println("3) View purchased courses");
        System.out.println("4) Watch a Video");
        System.out.println("5) Rate a Course");
        System.out.println("0) Log out");
        System.out.print("Choose an option: ");
    }

    @Override
    public boolean handleChoice(String choice) throws IOException {
        switch (choice) {
            case "1":
                searchAndAdd();
                return true;
            case "2":
                viewCartAndPurchase();
                return true;
            case "3":
                viewPurchased();
                return true;
            case "4":
                watchVideo();
                return true;
            case "5":
                rateCourse();
                return true;
            case "0":
                return false;
            default:
                System.out.println("Invalid option.");
                return true;
        }
    }

    private void searchAndAdd() throws IOException {
        System.out.print("Enter keyword to search courses (leave empty to list all): ");
        String kw = scan.nextLine().trim();
        List<Course> courses = courseService.searchCourses(kw);

        if (courses.isEmpty()) {
            System.out.println("No courses found.");
            return;
        }
        System.out.println("Courses:");
        for (Course c : courses) {
            System.out.printf("%s) %s – $%.2f%n",
                    c.getId(), c.getTitle(), c.getPrice());
        }

        System.out.print("Enter course ID to add to cart (or 0 to cancel): ");
        String id = scan.nextLine().trim();
        if ("0".equalsIgnoreCase(id)) return;

        // Normalize to the stored ID format
        id = id.toUpperCase();

        if (courseRepo.findById(id).isEmpty()) { System.out.println("Course not found."); return; }
        // 1) Already purchased?
        if (currentUser.getPurchased().contains(id)) {
            System.out.println("you have already purchased that course.");
            return;
        }

        // 2) Already in cart?
        if (currentUser.getCart().stream().map(CartItem::getCourseId).anyMatch(id::equals)) {
            System.out.println("that course is already in your cart.");
            return;
        }

        // 3) Otherwise add to cart
        try {
            studentService.addCourseToCart(currentUser.getId(), id);
            System.out.println("Course added to cart successfully.");
        } catch (IOException e) {
            System.out.println("Error adding to cart: " + e.getMessage());
        }
    }


    private void viewCartAndPurchase() throws IOException {
        List<CartItem> cart = currentUser.getCart();
        if (cart.isEmpty()) {
            System.out.println("Your cart is empty.");
            return;
        }

        // 1) Display the cart
        System.out.println("Your cart:");
        // Extract course IDs from CartItem
        List<String> courseIds = cart.stream()
                .map(CartItem::getCourseId)
                .collect(Collectors.toList());
        // Fetch and list the courses
        List<Course> courses = courseRepo.findByIds(courseIds);
        courses.forEach(c ->
                System.out.printf("%s) %s – $%.2f%n",
                        c.getId(), c.getTitle(), c.getPrice())
        );

        // 2) Choose one to purchase
        System.out.print("Enter the ID of the course to purchase (or 0 to cancel): ");
        String choice = scan.nextLine().trim();
        if ("0".equalsIgnoreCase(choice)) {
            System.out.println("Purchase cancelled.");
            return;
        }
        choice = choice.toUpperCase();

        if (!courseIds.contains(choice)) {
            System.out.println("Course is not in your cart.");
            return;
        }
        System.out.print("Confirm simulated purchase? (y/n): ");
        if (!scan.nextLine().trim().equalsIgnoreCase("y")) return;
        studentService.purchaseCourse(currentUser.getId(), choice);
        System.out.println("Course purchased successfully!");
        
        // (Optional) show updated cart
        System.out.println("Remaining in cart:");
        currentUser.getCart().forEach(ci -> System.out.println("  " + ci.getCourseId()));
    }


    private void viewPurchased() {
        List<String> bought = currentUser.getPurchased();
        if (bought.isEmpty()) {
            System.out.println("No purchases yet."); return;
        }
        System.out.println("My learning page:");
        courseRepo.findByIds(bought).forEach(c -> System.out.printf("%s) %s - $%.2f%n", c.getId(), c.getTitle(), c.getPrice()));
    }
    private void rateCourse() {
        // 1) If you haven’t watched anything, bail out
        if (watchedCourses.isEmpty()) {
            System.out.println("You can only rate courses you’ve watched at least one video from.");
            return;
        }

        // 2) List only the watched courses
        System.out.println("Courses you’ve watched:");
        for (String cid : watchedCourses) {
            try {
                Course c = courseService.getCourseById(cid);
                System.out.printf("  %s) %s%n", c.getId(), c.getTitle());
            } catch (IOException e) {
                // shouldn’t happen if your watch logic is consistent
            }
        }

        // 3) Prompt for which to rate
        System.out.print("Enter the ID of the course you want to rate (or 0 to cancel): ");
        String courseId = scan.nextLine().trim().toUpperCase();
        if ("0".equalsIgnoreCase(courseId)) return;

        if (!watchedCourses.contains(courseId)) {
            System.out.println("Error: you haven’t watched that course.");
            return;
        }

        // 4) Prompt for rating
        System.out.print("Enter your rating (1.0–5.0): ");
        double rating;
        try {
            rating = Double.parseDouble(scan.nextLine().trim());
            if (rating < 1.0 || rating > 5.0) {
                System.out.println("Rating must be between 1.0 and 5.0");
                return;
            }
        } catch (NumberFormatException e) {
            System.out.println("Invalid number format.");
            return;
        }

        // 5) Delegate to the service
        try {
            courseService.rateCourse(courseId, rating);
            System.out.println("Thanks! Your rating has been recorded.");
        } catch (IOException e) {
            System.out.println("Error saving rating: " + e.getMessage());
        }
    }

    private void watchVideo() {
        try {
            // 1) List purchased courses
            System.out.println("Your purchased courses:");
            List<Course> purchased = courseService.findPurchasedByStudent(currentUser.getId());
            if (purchased.isEmpty()) {
                System.out.println("  (none)");
                return;
            }
            purchased.forEach(c ->
                    System.out.printf("  %s) %s%n", c.getId(), c.getTitle())
            );

            // 2) Select a course
            System.out.print("Enter course ID to view its videos: ");
            String courseId = scan.nextLine().trim().toUpperCase();
            boolean owns = purchased.stream()
                    .anyMatch(c -> c.getId().equals(courseId));
            if (!owns) {
                System.out.println("You have not purchased that course.");
                return;
            }

            // 3) List videos in that course
           List<Video> vids= videoRepository.findByCourseId(courseId);

            if (vids.isEmpty()) {
                System.out.println("This course has no videos.");
                return;
            }
            vids.forEach(v ->
                    System.out.printf("  %s) %s — %d min%n",
                            v.getId(), v.getTopic(), v.getTime())
            );

            // 4) Choose a video
            System.out.print("Enter video ID to watch: ");
            String videoId = scan.nextLine().trim().toUpperCase();
            Video selected = vids.stream()
                    .filter(v -> v.getId().equals(videoId))
                    .findFirst()
                    .orElse(null);
            if (selected == null) {
                System.out.println("Invalid video ID.");
                return;
            }

            // 5) Compute & display start/end times
            LocalDateTime start = LocalDateTime.now();
            LocalDateTime end   = start.plusMinutes(selected.getTime());
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
            System.out.println("Now watching: " + selected.getTopic());
            System.out.println("Start at: " + start.format(fmt));
         //   System.out.println("Will end at:   " + end.format(fmt));
            watchedCourses.add(selected.getCourseId());
            int totalSeconds = selected.getTime() * 60;


            for (int elapsed = 0; elapsed <= totalSeconds; elapsed++) {
                // compute h:mm:ss
                int hours   = elapsed / 3600;
                int minutes = (elapsed % 3600) / 60;
                int seconds = elapsed % 60;

                // print on the same console line (overwrite)
                System.out.printf("\r%02d:%02d:%02d", hours, minutes, seconds);

                // sleep for one second (until next tick)
                if (elapsed < totalSeconds) {
                    try {
                        Thread.sleep(1000);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        System.out.println("\nVideo playback interrupted.");
                        return;
                    }
                }
            }
            System.out.println("Video finished");
        } catch (IOException e) {
            System.out.println("Error during video playback: " + e.getMessage());
        }
    }
}