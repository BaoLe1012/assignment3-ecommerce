import java.util.Arrays;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

/**
 * This class handles all the I/O operations.
 * All System.out.println() and Scanner operations are defined in this class.
 * This class follows the Singleton pattern.
 */
public class IOInterface {

    private static final int PAGE_SIZE = 10;
    private static final String LINE = "------------------------------------------------------------";

    // ---- Singleton ----
    private static IOInterface instance;
    private static final Scanner SCANNER = new Scanner(System.in);

    private IOInterface() {
    }

    /**
     * Returns the single instance of IOInterface.
     * @return IOInterface instance
     */
    public static synchronized IOInterface getInstance() {
        if (instance == null) {
            instance = new IOInterface();
        }
        return instance;
    }

    // =====================================================================
    // 2.11.2
    // =====================================================================

    /**
     * Accept user input.
     * @param message The message to display for input prompt
     * @param numOfArgs The number of arguments expected
     * @return An array of strings containing the arguments
     */
    public String[] getUserInput(String message, int numOfArgs) {
        int size = Math.max(0, numOfArgs);
        String[] result = new String[size];
        Arrays.fill(result, "");

        System.out.print(message);
        String line;
        try {
            line = SCANNER.nextLine();
        } catch (NoSuchElementException | IllegalStateException e) {
            return result;               // no more input -> all empty strings
        }

        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return result;
        }

        // Arguments are separated by whitespace; extras ignored, missing ones stay ""
        String[] parts = trimmed.split("\\s+");
        for (int i = 0; i < size && i < parts.length; i++) {
            result[i] = parts[i];
        }
        return result;
    }

    // =====================================================================
    // 2.11.3
    // =====================================================================

    /**
     * Display the login menu with options: (1) Login, (2) Register, (3) Quit.
     * The admin account cannot be registered.
     */
    public void mainMenu() {
        System.out.println(LINE);
        System.out.println("                         MAIN MENU");
        System.out.println(LINE);
        System.out.println("  (1) Login");
        System.out.println("  (2) Register (customers only)");
        System.out.println("  (3) Quit");
        System.out.println(LINE);
    }

    // =====================================================================
    // 2.11.4
    // =====================================================================

    /**
     * Display the admin menu with options:
     * (1) Show products
     * (2) Add customers
     * (3) Show customers
     * (4) Show orders
     * (5) Generate test data
     * (6) Generate all statistical figures
     * (7) Delete all data
     * (8) Logout
     */
    public void adminMenu() {
        System.out.println(LINE);
        System.out.println("                         ADMIN MENU");
        System.out.println(LINE);
        System.out.println("  (1) Show products");
        System.out.println("  (2) Add customers");
        System.out.println("  (3) Show customers");
        System.out.println("  (4) Show orders");
        System.out.println("  (5) Generate test data");
        System.out.println("  (6) Generate all statistical figures");
        System.out.println("  (7) Delete all data");
        System.out.println("  (8) Logout");
        System.out.println(LINE);
    }

    // =====================================================================
    // 2.11.5
    // =====================================================================

    /**
     * Display the customer menu with options:
     * (1) Show profile
     * (2) Update profile
     * (3) Show products (user input could be "3 keyword" or "3")
     * (4) Show history orders
     * (5) Generate all consumption figures
     * (6) Logout
     */
    public void customerMenu() {
        System.out.println(LINE);
        System.out.println("                       CUSTOMER MENU");
        System.out.println(LINE);
        System.out.println("  (1) Show profile");
        System.out.println("  (2) Update profile");
        System.out.println("  (3) Show products   (enter \"3\" or \"3 keyword\")");
        System.out.println("  (4) Show history orders");
        System.out.println("  (5) Generate all consumption figures");
        System.out.println("  (6) Logout");
        System.out.println(LINE);
    }

    // =====================================================================
    // 2.11.6
    // =====================================================================

    /**
     * Prints out different types of lists (Customer, Product, Order).
     * Shows row number, page number, and total page number.
     * @param userRole The role of the current user
     * @param listType The type of list to display
     * @param objectList The list of objects to display
     * @param pageNumber The current page number
     * @param totalPages The total number of pages
     */
    public void showList(String userRole, String listType, List<?> objectList,
                         int pageNumber, int totalPages) {
        String type = listType == null ? "" : listType.trim();

        if (!type.equalsIgnoreCase("Customer")
                && !type.equalsIgnoreCase("Product")
                && !type.equalsIgnoreCase("Order")) {
            printErrorMessage("IOInterface.showList", "Unknown list type: " + listType);
            return;
        }

        // Only admins may view the customer list
        if (type.equalsIgnoreCase("Customer") && !"admin".equalsIgnoreCase(userRole)) {
            printErrorMessage("IOInterface.showList", "Only admin can view the customer list.");
            return;
        }

        System.out.println(LINE);
        System.out.println("  " + capitalize(type) + " List"
                + (userRole == null ? "" : "  (" + userRole + ")"));
        System.out.println(LINE);

        if (objectList == null || objectList.isEmpty()) {
            System.out.println("  No " + type.toLowerCase() + "s found.");
        } else {
            int page = Math.max(1, pageNumber);
            int startRow = (page - 1) * PAGE_SIZE + 1;   // row numbers continue across pages
            for (int i = 0; i < objectList.size(); i++) {
                System.out.println("  " + (startRow + i) + ". " + objectList.get(i));
            }
        }

        System.out.println(LINE);
        System.out.println("  Page " + Math.max(1, pageNumber) + " / " + Math.max(1, totalPages));
        System.out.println(LINE);
    }

    // =====================================================================
    // 2.11.7
    // =====================================================================

    /**
     * Prints out an error message and shows where the error occurred.
     * @param errorSource The source of the error
     * @param errorMessage The error message
     */
    public void printErrorMessage(String errorSource, String errorMessage) {
        System.out.println("[ERROR] " + errorSource + ": " + errorMessage);
    }

    // =====================================================================
    // 2.11.8
    // =====================================================================

    /**
     * Print out the given message.
     * @param message The message to print
     */
    public void printMessage(String message) {
        System.out.println(message);
    }

    // =====================================================================
    // 2.11.9
    // =====================================================================

    /**
     * Print out the object using the toString() method.
     * @param targetObject The object to print
     */
    public void printObject(Object targetObject) {
        System.out.println(targetObject == null ? "null" : targetObject.toString());
    }

    // ---- helper ----
    private static String capitalize(String s) {
        if (s.isEmpty()) return s;
        return Character.toUpperCase(s.charAt(0)) + s.substring(1).toLowerCase();
    }
}
