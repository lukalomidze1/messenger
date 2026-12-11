package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;

class UserDaoTest{
    private UserDao userDao;

    @BeforeEach
    void setUp() throws Exception{
        Database database = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "password");
        userDao = new UserDao(database);
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void testRegister() throws Exception{
        User user = userDao.register("luka", "1234");
        if (user == null || user.getId() <= 0){
            throw new RuntimeException("register should return user with id");
        }
        if (!user.getUsername().equals("luka") || user.getCreatedAt() == null){
            throw new RuntimeException("User fields are wrong");
        }
    }

    @Test
    void testDuplicateUsername() throws Exception{
        userDao.register("luka", "1234");
        boolean threw = false;
        try{
            userDao.register("luka", "5678");
        } catch (UsernameTakenException e){
            threw = true;
            if (!e.getMessage().equals("Username luka is taken")){
                throw new RuntimeException("Wrong exception message: " + e.getMessage());
            }
        }
        if (!threw){
            throw new RuntimeException("Expected UsernameTakenException");
        }
    }

    @Test
    void testUnknownUser() throws Exception{
        if (userDao.findByUsername("nobody") != null){
            throw new RuntimeException("Unknown user should return null");
        }
    }

    @Test
    void testCheckLogin() throws Exception{
        userDao.register("nino", "pass123");
        if (userDao.checkLogin("nino", "pass123") == null){
            throw new RuntimeException("Valid login should return user");
        }
        if (userDao.checkLogin("nino", "wrong") != null){
            throw new RuntimeException("Wrong password should return null");
        }
        if (userDao.checkLogin("ghost", "pass123") != null){
            throw new RuntimeException("Unknown user login should return null");
        }
    }
}
