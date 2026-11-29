import java.io.File;
import java.io.FileWriter;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class AdminOperation {
    //same UserOperation
    //static one obj
    private static AdminOperation instance;
    private AdminOperation(){
    }

    public static AdminOperation getInstance(){
        if(instance == null){
            instance = new AdminOperation();
        }
        return instance;
    }
    //make register
    public void registerAdmin(){
        UserOperation userOp = UserOperation.getInstance();

        //default inf
        String adminUserName= "admin";
        String adminRawPassword= "admin123";

        if(userOp.checkUsernameExist(adminUserName)){
            return ;
        }
        String userId= userOp.generateUniqueUserId();
        String encryptedPassword= userOp.encryptPassword(adminRawPassword);

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd-MM-yyyy_HH:mm:ss");
        String registerTime = LocalDateTime.now().format(formatter);

        Admin admin = new Admin(userId, adminUserName, encryptedPassword, registerTime, "admin");
        
        try{
            File file= new File("data/users.txt");
            if(file.getParentFile() != null){
                file.getParentFile().mkdirs();// create data if it do not find
            }
            try (PrintWriter out = new PrintWriter(new FileWriter(file, true))){
                out.println(admin.toString());
            }
        }
        catch (Exception e){
            e.printStackTrace();
        }
    }
}
