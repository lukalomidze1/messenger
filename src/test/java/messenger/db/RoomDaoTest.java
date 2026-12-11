package messenger.db;

import messenger.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class RoomDaoTest{
    private RoomDao roomDao;

    @BeforeEach
    void setUp() throws Exception{
        Database database = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "password");
        roomDao = new RoomDao(database);
        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void testGeneralExists() throws Exception{
        Room room = roomDao.findByName("general");
        if (room == null || !room.getName().equals("general")){
            throw new RuntimeException("general room should exist");
        }
    }

    @Test
    void testFindOrCreate() throws Exception{
        Room room1 = roomDao.findOrCreate("games");
        Room room2 = roomDao.findOrCreate("games");
        if (room1.getId() != room2.getId()){
            throw new RuntimeException("findOrCreate should return the same room");
        }
        if (roomDao.findAll().size() != 2){
            throw new RuntimeException("Expected 2 rooms in total");
        }
    }

    @Test
    void testFindAll() throws Exception{
        roomDao.create("music");
        roomDao.create("anime");
        roomDao.create("games");

        List<String> names = new ArrayList<>();
        for (Room room : roomDao.findAll()){
            names.add(room.getName());
        }
        if (!names.equals(Arrays.asList("anime", "games", "general", "music"))){
            throw new RuntimeException("Rooms are not sorted alphabetically");
        }
    }
}