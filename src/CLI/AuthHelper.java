// src/cli/AuthHelper.java
package CLI;

import model.user.Student;
import model.user.Teacher;
import model.user.Manager;
import service.*;

import java.io.IOException;
import java.util.Scanner;

public class AuthHelper {
    /**
     * Runs the authentication sub-menu and returns the logged-in User,
     * or null if the user backs out.
     */
    public static Object handleAuth(
            StudentService studentSvc,
            TeacherService teacherSvc,
            ManagerService managerSvc,
            Scanner scan
    ) {
        while (true) {
            System.out.println("\n-- Authentication Menu --");
            System.out.println("1) Sign up");
            System.out.println("2) Log in");
            System.out.println("0) Back");
            System.out.print("Choose an option: ");
            String choice = scan.nextLine().trim();
            switch (choice) {
                case "1":
                    Object u1 = doSignUp(studentSvc, teacherSvc, managerSvc, scan);
                    if (u1 != null) return u1;
                    break;
                case "2":
                    Object u2 = doLogIn(studentSvc, teacherSvc, managerSvc, scan);
                    if (u2 != null) return u2;
                    break;
                case "0":
                    return null;
                default:
                    System.out.println("Invalid option.");
            }
        }
    }

    public static Object doSignUp(
            StudentService ss,
            TeacherService ts,
            ManagerService ms,
            Scanner scan
    ) {
        while (true) {
            System.out.println("\nSign up as:\n 1) Student\n 2) Teacher\n 3) Manager\n 0) Cancel");
            System.out.print("Choose type: ");
            String type = scan.nextLine().trim();
            if ("0".equals(type)) {
                // user chose to cancel
                return null;
            }

            // collect common fields
            System.out.print("First name: ");
            String name    = scan.nextLine().trim();
            System.out.print("Surname: ");
            String surname = scan.nextLine().trim();
            System.out.print("Phone: ");
            String phone   = scan.nextLine().trim();
            System.out.print("Gender: ");
            String gender  = scan.nextLine().trim();
            System.out.print("Email(Please, write valid mail address with @-.com): ");
            String email   = scan.nextLine().trim();
            System.out.print("Password(Password must include at least one letter): ");
            String pwd     = scan.nextLine().trim();

            try {
                switch (type) {
                    case "1":
                        Student s = ss.signUp(name, surname, phone, email, gender, pwd);
                        System.out.println("Student account created! Welcome, " + s.getName());
                        return s;
                    case "2":
                        Teacher t = ts.signUp(name, surname, phone, email, gender, pwd);
                        System.out.println("Teacher account created! Welcome, " + t.getName());
                        return t;
                    case "3":
                        Manager m = ms.signUp(name, surname, phone, email, gender, pwd);
                        System.out.println("Manager account created! Welcome, " + m.getName());
                        return m;
                    default:
                        System.out.println("Invalid choice. Please select 1, 2, 3, or 0.");
                        // loop back to re-prompt type
                        continue;
                }
            }
            catch (ValidationException ve) {
                // e.g. bad email format or weak password
                System.out.println(ve.getMessage());
                System.out.println("Please fix your input and try again.\n");
                // loop will re-prompt everything
            }
            catch (UserAlreadyExistsException uae) {
                // duplicate email—cannot retry here
                System.out.println(uae.getMessage());
                System.out.println("Try logging in instead.\n");
                return null;
            }
            catch (IOException ioe) {
                // unexpected I/O error—abort sign-up
                System.out.println("Error saving account: " + ioe.getMessage());
                return null;
            }
        }
    }

    private static Object doLogIn(
            StudentService ss, TeacherService ts, ManagerService ms,
            Scanner scan
    ) {
        System.out.println("Log in as:\n1) Student\n2) Teacher\n3) Manager");
        System.out.print("Choose type: ");
        String type = scan.nextLine().trim();
        System.out.print("Email: ");    String email = scan.nextLine().trim();
        System.out.print("Password: "); String pwd   = scan.nextLine().trim();
        try {
            switch (type) {
                case "1":
                    Student s = ss.login(email, pwd);
                    System.out.println("Welcome back, student " + s.getName());
                    return s;
                case "2":
                    Teacher t = ts.login(email, pwd);
                    System.out.println("Welcome back, teacher " + t.getName());
                    return t;
                case "3":
                    Manager m = ms.login(email, pwd);
                    System.out.println("Welcome back, manager " + m.getName());
                    return m;
                default:
                    System.out.println("Invalid type.");
            }
        } catch (AuthenticationException e) {
            System.out.println("Invalid credentials.");
        } catch (IOException e) {
            System.out.println("Error reading accounts: " + e.getMessage());
        }
        return null;
    }
}
