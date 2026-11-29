import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartUtils;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.data.category.DefaultCategoryDataset;

import java.io.BufferedWriter;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.Year;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Contains all the operations related to the order.
 * This class follows the Singleton pattern.
 */
public class OrderOperation {

    // ---- Constants (not class state) ----
    private static final String ORDER_FILE = "data/orders.txt";
    private static final String USER_FILE = "data/users.txt";
    private static final String FIGURE_FOLDER = "data/figure";
    private static final int PAGE_SIZE = 10;
    private static final DateTimeFormatter TIME_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss");
    private static final String[] MONTHS = {
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    };
    private static final Pattern FIELD_PATTERN =
            Pattern.compile("\"(\\w+)\"\\s*:\\s*\"((?:[^\"\\\\]|\\\\.)*)\"");
    private static final Random RANDOM = new Random();

    // ---- Singleton ----
    private static OrderOperation instance;

    private OrderOperation() {
    }

    /**
     * Returns the single instance of OrderOperation.
     * @return OrderOperation instance
     */
    public static synchronized OrderOperation getInstance() {
        if (instance == null) {
            instance = new OrderOperation();
        }
        return instance;
    }

    // =====================================================================
    // 2.10.2
    // =====================================================================

    /**
     * Generates and returns a 5-digit unique order id starting with "o_".
     * @return A string such as o_12345 (null if all 100000 ids are used)
     */
    public String generateUniqueOrderId() {
        Set<String> used = new HashSet<>();
        for (Order o : readAllOrders()) {
            used.add(o.getOrderId());
        }
        if (used.size() >= 100000) {
            return null;
        }
        String id;
        do {
            id = String.format("o_%05d", RANDOM.nextInt(100000));
        } while (used.contains(id));
        return id;
    }

    // =====================================================================
    // 2.10.3
    // =====================================================================

    /**
     * Creates a new order with a unique order id and saves it to the
     * data/orders.txt file.
     * @param customerId The ID of the customer making the order
     * @param productId The ID of the product being ordered
     * @param createTime The time of order creation (null for current time)
     * @return true if successful, false otherwise
     */
    public boolean createAnOrder(String customerId, String productId, String createTime) {
        if (isBlank(customerId) || isBlank(productId)) {
            return false;
        }
        String orderId = generateUniqueOrderId();
        if (orderId == null) {
            return false;
        }
        String time = isBlank(createTime) ? LocalDateTime.now().format(TIME_FORMAT) : createTime;

        Order order = new Order(orderId, customerId, productId, time);
        return appendOrders(List.of(order));
    }

    // =====================================================================
    // 2.10.4
    // =====================================================================

    /**
     * Deletes the order from the data/orders.txt file based on order_id.
     * @param orderId The ID of the order to delete
     * @return true if successful, false otherwise
     */
    public boolean deleteOrder(String orderId) {
        if (orderId == null) return false;
        List<Order> all = readAllOrders();
        boolean removed = all.removeIf(o -> orderId.equals(o.getOrderId()));
        if (removed) {
            return writeAllOrders(all);
        }
        return false;
    }

    // =====================================================================
    // 2.10.5
    // =====================================================================

    /**
     * Retrieves one page of orders from the database belonging to the
     * given customer. One page contains a maximum of 10 items.
     * @param customerId The ID of the customer
     * @param pageNumber The page number to retrieve
     * @return A list of Order objects, current page number, and total pages
     */
    public OrderListResult getOrderList(String customerId, int pageNumber) {
        List<Order> mine = new ArrayList<>();
        if (customerId == null || customerId.isEmpty() || customerId.equalsIgnoreCase("admin")) {
            mine = readAllOrders();
        } else {
            for (Order o : readAllOrders()) {
                if (customerId.equals(o.getUserId())) {
                    mine.add(o);
                }
            }
        }

        int totalPages = Math.max(1, (int) Math.ceil(mine.size() / (double) PAGE_SIZE));
        int page = Math.max(1, Math.min(pageNumber, totalPages));

        int from = (page - 1) * PAGE_SIZE;
        int to = Math.min(from + PAGE_SIZE, mine.size());
        List<Order> pageItems = from < to ? new ArrayList<>(mine.subList(from, to)) : new ArrayList<>();

        return new OrderListResult(pageItems, page, totalPages);
    }

    // =====================================================================
    // 2.10.6
    // =====================================================================

    /**
     * Automatically generates test data including customers and orders.
     * Creates 10 customers and randomly generates 50-200 orders for each.
     * Order times should be scattered across different months of the year.
     */
    public void generateTestOrderData() {
        List<Product> products = ProductOperation.getInstance().getProductListByKeyword("");
        if (products.isEmpty()) {
            System.out.println("No products found. Please extract products first.");
            return;
        }

        CustomerOperation customerOp = CustomerOperation.getInstance();
        int year = Year.now().getValue();

        // Collect existing ids once so every new order id stays unique
        Set<String> usedIds = new HashSet<>();
        for (Order o : readAllOrders()) usedIds.add(o.getOrderId());

        List<Order> newOrders = new ArrayList<>();
        for (int i = 0; i < 10; i++) {
            // Username: letters/underscore only; password: letters + digits
            String userName = "test_customer_" + (char) ('a' + i);
            String password = "Test" + (1000 + i);
            String email = "test_customer_" + (char) ('a' + i) + "@gmail.com";
            String mobile = "04" + String.format("%08d", RANDOM.nextInt(100_000_000));

            customerOp.registerCustomer(userName, password, email, mobile);

            String customerId = findUserIdByName(userName);
            if (customerId == null) {
                System.out.println("Cannot create test customer " + userName);
                continue;
            }

            int orderCount = 50 + RANDOM.nextInt(151);     // 50..200
            for (int j = 0; j < orderCount; j++) {
                if (usedIds.size() >= 100000) break;
                String orderId;
                do {
                    orderId = String.format("o_%05d", RANDOM.nextInt(100000));
                } while (usedIds.contains(orderId));
                usedIds.add(orderId);

                Product p = products.get(RANDOM.nextInt(products.size()));
                newOrders.add(new Order(orderId, customerId, p.getProId(), randomTime(year)));
            }
        }

        appendOrders(newOrders);
        System.out.println("Generated " + newOrders.size() + " test orders.");
    }

    // =====================================================================
    // 2.10.7
    // =====================================================================

    /**
     * Generates a chart showing the consumption (sum of order prices)
     * across 12 different months for the given customer.
     * @param customerId The ID of the customer
     */
    public void generateSingleCustomerConsumptionFigure(String customerId) {
        if (customerId == null) return;
        double[] monthly = monthlyConsumption(customerId);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int m = 0; m < 12; m++) {
            dataset.addValue(monthly[m], "Consumption", MONTHS[m]);
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Monthly Consumption of Customer " + customerId, "Month", "Total Price",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        saveChart(chart, "single_customer_consumption_" + customerId + ".png", 1000, 600);
    }

    // =====================================================================
    // 2.10.8
    // =====================================================================

    /**
     * Generates a chart showing the consumption (sum of order prices)
     * across 12 different months for all customers.
     */
    public void generateAllCustomersConsumptionFigure() {
        double[] monthly = monthlyConsumption(null);

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int m = 0; m < 12; m++) {
            dataset.addValue(monthly[m], "Consumption", MONTHS[m]);
        }

        JFreeChart chart = ChartFactory.createLineChart(
                "Monthly Consumption of All Customers", "Month", "Total Price",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        saveChart(chart, "all_customers_consumption.png", 1000, 600);
    }

    // =====================================================================
    // 2.10.9
    // =====================================================================

    /**
     * Generates a graph showing the top 10 best-selling products
     * sorted in descending order.
     */
    public void generateAllTop10BestSellersFigure() {
        Map<String, Integer> sales = new HashMap<>();
        for (Order o : readAllOrders()) {
            sales.merge(o.getProId(), 1, Integer::sum);
        }

        List<Map.Entry<String, Integer>> entries = new ArrayList<>(sales.entrySet());
        entries.sort(Map.Entry.<String, Integer>comparingByValue().reversed());

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        for (int i = 0; i < Math.min(10, entries.size()); i++) {
            Map.Entry<String, Integer> e = entries.get(i);
            dataset.addValue(e.getValue(), "Sold", e.getKey());
        }

        JFreeChart chart = ChartFactory.createBarChart(
                "Top 10 Best-Selling Products", "Product ID", "Number of Orders",
                dataset, PlotOrientation.VERTICAL, false, true, false);

        saveChart(chart, "top10_best_sellers.png", 1100, 600);
    }

    // =====================================================================
    // 2.10.10
    // =====================================================================

    /**
     * Removes all data in the data/orders.txt file.
     */
    public void deleteAllOrders() {
        writeAllOrders(new ArrayList<>());
    }

    // =====================================================================
    // Private helpers
    // =====================================================================

    /** Sum of product current prices per month (customerId null = all customers). */
    private double[] monthlyConsumption(String customerId) {
        Map<String, Double> prices = new HashMap<>();
        for (Product p : ProductOperation.getInstance().getProductListByKeyword("")) {
            prices.put(p.getProId(), p.getProCurrentPrice());
        }

        double[] monthly = new double[12];
        for (Order o : readAllOrders()) {
            if (customerId != null && !customerId.equals(o.getUserId())) continue;
            int month = monthOf(o.getOrderTime());
            if (month < 1) continue;
            monthly[month - 1] += prices.getOrDefault(o.getProId(), 0.0);
        }
        return monthly;
    }

    /** Returns month 1..12 from "dd-MM-yyyy_HH:mm:ss", or -1 if invalid. */
    private int monthOf(String time) {
        if (time == null) return -1;
        try {
            return LocalDateTime.parse(time, TIME_FORMAT).getMonthValue();
        } catch (DateTimeParseException e) {
            return -1;
        }
    }

    /** Random time within the given year (day 1..28 so every month is valid). */
    private String randomTime(int year) {
        LocalDateTime t = LocalDateTime.of(year,
                1 + RANDOM.nextInt(12),
                1 + RANDOM.nextInt(28),
                RANDOM.nextInt(24),
                RANDOM.nextInt(60),
                RANDOM.nextInt(60));
        return t.format(TIME_FORMAT);
    }

    /** Looks up a user's id in data/users.txt by user name. */
    private String findUserIdByName(String userName) {
        Path path = Paths.get(USER_FILE);
        if (!Files.exists(path)) return null;
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                Map<String, String> f = parseFields(line);
                if (userName.equals(f.get("user_name"))) {
                    return f.get("user_id");
                }
            }
        } catch (IOException e) {
            System.out.println("Cannot read " + USER_FILE + ": " + e.getMessage());
        }
        return null;
    }

    /** Reads every order stored in data/orders.txt. */
    private List<Order> readAllOrders() {
        List<Order> list = new ArrayList<>();
        Path path = Paths.get(ORDER_FILE);
        if (!Files.exists(path)) return list;
        try {
            for (String line : Files.readAllLines(path, StandardCharsets.UTF_8)) {
                if (line.trim().isEmpty()) continue;
                Map<String, String> f = parseFields(line);
                if (!f.containsKey("order_id")) continue;
                list.add(new Order(
                        f.get("order_id"),
                        f.getOrDefault("user_id", ""),
                        f.getOrDefault("pro_id", ""),
                        f.getOrDefault("order_time", "")));
            }
        } catch (IOException e) {
            System.out.println("Cannot read " + ORDER_FILE + ": " + e.getMessage());
        }
        return list;
    }

    /** Overwrites data/orders.txt with the given orders. */
    private boolean writeAllOrders(List<Order> orders) {
        return writeOrders(orders, StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING,
                StandardOpenOption.WRITE);
    }

    /** Appends orders to the end of data/orders.txt. */
    private boolean appendOrders(List<Order> orders) {
        return writeOrders(orders, StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    private boolean writeOrders(List<Order> orders, StandardOpenOption... options) {
        Path path = Paths.get(ORDER_FILE);
        try {
            if (path.getParent() != null) Files.createDirectories(path.getParent());
            try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8, options)) {
                for (Order o : orders) {
                    writer.write(formatOrder(o));
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Cannot write " + ORDER_FILE + ": " + e.getMessage());
            return false;
        }
    }

    /** Order -> {"order_id":"o_12345", "user_id":"...", "pro_id":"...", "order_time":"..."} */
    private String formatOrder(Order o) {
        return "{"
                + "\"order_id\":\"" + esc(o.getOrderId()) + "\", "
                + "\"user_id\":\"" + esc(o.getUserId()) + "\", "
                + "\"pro_id\":\"" + esc(o.getProId()) + "\", "
                + "\"order_time\":\"" + esc(o.getOrderTime()) + "\""
                + "}";
    }

    private Map<String, String> parseFields(String line) {
        Map<String, String> f = new HashMap<>();
        Matcher m = FIELD_PATTERN.matcher(line);
        while (m.find()) {
            f.put(m.group(1), m.group(2).replace("\\\"", "\"").replace("\\\\", "\\"));
        }
        return f;
    }

    /** Saves a chart as PNG into data/figure. */
    private void saveChart(JFreeChart chart, String fileName, int width, int height) {
        try {
            File dir = new File(FIGURE_FOLDER);
            if (!dir.exists()) dir.mkdirs();
            File out = new File(dir, fileName);
            ChartUtils.saveChartAsPNG(out, chart, width, height);
            System.out.println("Figure saved to " + out.getPath());
        } catch (IOException e) {
            System.out.println("Cannot save figure " + fileName + ": " + e.getMessage());
        }
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String esc(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
