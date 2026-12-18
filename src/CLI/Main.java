package CLI;

import java.io.IOException;
import java.nio.file.*;

public class Main {
    public static void main(String[] args) {
        System.out.println("Educational demo only: use fictional accounts and no real payment details.");
        // CSV file paths
        String studentCsv = "runtime-data/StudentInfo.csv";
        String teacherCsv = "runtime-data/TeachersInfo.csv";
        String managerCsv = "runtime-data/ManagerInfo.csv";
        String courseCsv  = "runtime-data/Courses.csv";
        String videoCsv   = "runtime-data/Videos.csv";

        try {
            Files.createDirectories(Path.of("runtime-data"));
            for (String file : new String[]{studentCsv, teacherCsv, managerCsv, courseCsv, videoCsv}) {
                Path target = Path.of(file);
                Path seed = Path.of("data").resolve(target.getFileName());
                if (!Files.exists(target) && Files.exists(seed)) Files.copy(seed, target);
            }
            CLIController cli = new CLIController(
                    studentCsv,
                    teacherCsv,
                    managerCsv,
                    courseCsv,
                    videoCsv
            );
            cli.start();
        } catch (IOException e) {
            System.err.println("Failed to start application: " + e.getMessage());
            System.exit(1);
        }
    }
}
