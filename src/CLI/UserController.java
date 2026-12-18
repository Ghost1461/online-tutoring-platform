package CLI;

import java.io.IOException;

/**
 * Defines the contract for role-specific CLI menus and actions.
 */
public interface UserController {
    /**
     * Display the menu options for this user role.
     */
    void showMenu();

    /**
     * Process a user choice input.
     * @return true to continue this menu loop, false to exit back to main.
     */
    boolean handleChoice(String choice) throws IOException;
}