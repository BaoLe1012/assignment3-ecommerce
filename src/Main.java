public class Main {
    //Singleton to make sure program no cash, run once
    private static final UserOperation userOp= UserOperation.getInstance();
    private static final CustomerOperation customerOp = CustomerOperation.getInstance();
    private static final AdmintOperation adminOp= AdmintOperation.getInstance();
    /*
    private static final IOInterface io = IOInterface.getInstance();
    private static final ProductOperation productOp = ProductOperation.getInstance();
    private static final OrderOperation orderOp = OrderOperation.getInstance();     
    */
    public static void main(String[] args){
        adminOp.registerAdmin();

        //main menu
        while(true){
            io.main.Menu();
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
                    io.printError("Invalid");
                    break;                                      
            }
        }
    }


    

}
