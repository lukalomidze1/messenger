package messenger.db;

import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.List;

class MessageDaoTest{
    private UserDao userDao;
    private RoomDao roomDao;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws Exception{
        Database database = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "password");
        userDao = new UserDao(database);
        roomDao = new RoomDao(database);
        messageDao = new MessageDao(database);
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void testSaveMessages() throws Exception{
        User user1 = userDao.register("luka", "1234");
        User user2 = userDao.register("nino", "1234");
        Room room = roomDao.findByName("general");

        Message message1 = messageDao.saveRoomMessage(user1.getId(), room.getId(), "hello");
        if (message1.getId() <= 0 || !message1.getSenderName().equals("luka") || message1.getSentAt() == null || message1.isPrivate()){
            throw new RuntimeException("Room message was not saved properly");
        }

        Message message2 = messageDao.savePrivateMessage(user1.getId(), user2.getId(), "secret");
        if (message2.getId() <= 0 || !message2.getSenderName().equals("luka") || message2.getSentAt() == null || !message2.isPrivate()){
            throw new RuntimeException("Private message was not saved properly");
        }

        if (messageDao.count() != 2){
            throw new RuntimeException("Expected 2 messages in database");
        }
    }

    @Test
    void testFindLastInRoom() throws Exception{
        User user = userDao.register("luka", "1234");
        Room room1 = roomDao.findByName("general");
        Room room2 = roomDao.create("games");

        for (int i = 1; i <= 25; i++){
            messageDao.saveRoomMessage(user.getId(), room1.getId(), "msg " + i);
        }
        messageDao.saveRoomMessage(user.getId(), room2.getId(), "other room msg");

        List<Message> history = messageDao.findLastInRoom(room1.getId(), 20);
        if (history.size() != 20){
            throw new RuntimeException("Expected 20 messages, got " + history.size());
        }
        if (!history.get(0).getText().equals("msg 6") || !history.get(19).getText().equals("msg 25")){
            throw new RuntimeException("Messages are not the newest 20 in oldest-first order");
        }
    }
}