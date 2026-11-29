public class Main {
    //Singleton to make sure program no cash, run once
    private static final UserOperation userOp= UserOperation.getInstance();
    private static final CustomerOperation customerOp = CustomerOperation.getInstance();
    private static final AdminOperation adminOp= AdminOperation.getInstance();
    
    private static final IOInterface io = IOInterface.getInstance();
    private static final ProductOperation productOp = ProductOperation.getInstance();
    private static final OrderOperation orderOp = OrderOperation.getInstance();     
    
    public static void main(String[] args){
        adminOp.registerAdmin();

        //main menu
        while(true){
            io.mainMenu();
            String[] input= io.getUserInput("Enter your choice (1-3): ",1);
            String choice = input[0];

            switch (choice) {
                case "1":
                    handleLogin();
                    break;
                
                case "2":
                    handleRegister();
                    break;
                
                case "3":
                    io.printMessage("Thank you-Goodbye");
                    return ;
                default:
                    io.printErrorMessage("Main.main", "Invalid choice. Enter 1, 2, 3.");
                    break;                                      
            }
        }
    }
    //road to role(admin / customer)
    private static void handleLogin(){
        String[] credentials = io.getUserInput("Enter user name and password: ", 2);
        String userName= credentials[0];
        String userPassword= credentials[1];

        User loggedInUser = userOp.login(userName, userPassword);
        if(loggedInUser== null){
            io.printErrorMessage("Main.handleLogin", "Invalid username or password");
        }
        else if (loggedInUser instanceof Admin){
            io.printMessage("\nLogin success. Welcome, " + loggedInUser.getUserName() + "!");
            handleAdminMenu(); // menu for admin
        }
        else if(loggedInUser instanceof User){
            io.printMessage("\nLogin successful. Welcome, "+ loggedInUser.getUserName() + "!");
            handleCustomerMenu((Customer) loggedInUser); //menu for customer
        }
    }

    //register new customer
    private static void handleRegister(){
        String[] regInfo = io.getUserInput("Enter user name, password, email, and mobile: ", 4);
        boolean success = customerOp.registerCustomer(regInfo[0], regInfo[1], regInfo[2], regInfo[3]);
        if(success){
            io.printMessage("Registration successful");
        }
        else {
            io.printErrorMessage("Main.handRegister","Registration failed. Check input formats.");
        }
    }

    //menu admin
    private static void handleAdminMenu(){
        while (true) {
            io.adminMenu();
            String[] input = io.getUserInput("Enter your choice: ", 1);
            String choice = input[0];

            switch (choice) {
                //show product
                case "1":
                    handlePagination("admin", "Product", null);
                    break;
                //add customer
                case "2":
                    handleRegister();
                    break;
                //show customer list
                case "3":
                    handlePagination("admin", "Customer", null);
                    break;
                //show order
                case "4":
                    handlePagination("admin", "Order", null);
                    break;
                //generate test data
                case "5":
                    orderOp.generateTestOrderData();
                    io.printMessage("Test data generated successfully.");
                    break;

                //Generate all statistical figures
                case "6":
                    productOp.generateCategoryFigure();
                    productOp.generateDiscountFigure();
                    productOp.generateLikesCountFigure();
                    productOp.generateDiscountLikesCountFigure();
                    orderOp.generateAllCustomersConsumptionFigure();
                    orderOp.generateAllTop10BestSellersFigure();
                    io.printMessage("All statistical figures generated successfully.");
                    break;
                //delete all
                case "7":
                    productOp.deleteAllProducts();
                    customerOp.deleteAllCustomers();
                    orderOp.deleteAllOrders();
                    io.printMessage("All data deleted successfully.");
                    break;
                 //Logout
                case "8":
                    io.printMessage("Logged out.");
                    return;
                default:
                    io.printErrorMessage("Main.handleAdminMenu", "Invalid choice. Please enter 1-8.");
                    break;
            }
        }
    }
    //Menu Customer
    private static void handleCustomerMenu(Customer customer) {
        while (true) {
            io.customerMenu();
            // Cho phép tối đa 2 tham số để hỗ trợ cả "3" và "3 keyword"
            String[] input = io.getUserInput("Enter your choice: ", 2);
            String choice = input[0];
            String keyword = input[1];

            switch (choice) {
                case "1": // 1. Show profile
                    io.printObject(customer);
                    break;

                case "2": // 2. Update profile
                    String[] updateArgs = io.getUserInput(
                        "Enter attribute (user_name, user_password, user_email, user_mobile) and new value: ", 2
                    );
                    boolean updated = customerOp.updateProfile(updateArgs[0], updateArgs[1], customer);
                    if (updated) {
                        io.printMessage("Profile updated successfully.");
                    } else {
                        io.printErrorMessage("Main.handleCustomerMenu", "Failed to update profile.");
                    }
                    break;

                case "3": // 3. Show products
                    if (keyword.isEmpty()) {
                        handlePagination("customer", "Product", null);
                    } else {
                        io.showList("customer", "Product", productOp.getProductListByKeyword(keyword), 1, 1);
                    }
                    break;

                case "4": // 4. Show history orders
                    handlePagination("customer", "Order", customer.getUserId());
                    break;

                case "5": // 5. Generate all consumption figures
                    orderOp.generateSingleCustomerConsumptionFigure(customer.getUserId());
                    io.printMessage("Consumption figure generated successfully.");
                    break;

                case "6": // 6. Logout
                    io.printMessage("Logged out.");
                    return;

                default:
                    io.printErrorMessage("Main.handleCustomerMenu", "Invalid choice. Please enter 1-6.");
                    break;
            }
        }
    }

    //cal page for both ( n: next; p: previous; b: back)
    private static void handlePagination(String userRole, String listType, String customerId){
        int currentPage =1;
        while (true) {
            int totalPages=1;
            if("Product".equals(listType)){
                ProductListResult res= productOp.getProductList(currentPage);
                totalPages = res.getTotalPages();
                io.showList(userRole, "Product", res.getProducts(), currentPage, totalPages);
            }

            else if ("Customer".equals(listType)){
                CustomerListResult res = customerOp.getCustomerList(currentPage);
                totalPages = res.getTotalPages();
                io.showList(userRole, "Customer", res.getCustomers(), currentPage, totalPages);
            } 

            else if ("Order".equals(listType)) {
                OrderListResult res = orderOp.getOrderList(customerId, currentPage);
                totalPages = res.getTotalPages();
                io.showList(userRole, "Order", res.getOrders(), currentPage, totalPages);
            }

            String prompt = "Customer".equals(listType)
                ? "Enter 'n' for next page, 'p' for previous page, 'b' to go back, or a customer ID to view details\nEnter your choice: "
                : "Enter 'n' for next page, 'p' for previous page, or 'b' to go back\nEnter your choice: ";

                String[] pageInput = io.getUserInput(prompt, 1);
            String cmd = pageInput[0];

            if ("b".equalsIgnoreCase(cmd)) {
                break;

            } else if ("n".equalsIgnoreCase(cmd)) {
                if (currentPage < totalPages) {
                    currentPage++;
                } else {
                    io.printErrorMessage("Main.handlePagination", "Already on the last page.");
                }

            } else if ("p".equalsIgnoreCase(cmd)) {
                if (currentPage > 1) {
                    currentPage--;
                } else {
                    io.printErrorMessage("Main.handlePagination", "Already on the first page.");
                }

            } else if ("Customer".equals(listType) && cmd.startsWith("u_")) {
                handlePagination("admin", "Order", cmd);

            } else {
                io.printErrorMessage("Main.handlePagination", "Invalid input.");
            }
        }
    }
    
}
