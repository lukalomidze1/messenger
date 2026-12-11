package messenger.db;

import messenger.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class RoomDao{
    private Database db;

    public RoomDao(Database db){
        this.db = db;
    }

    public Room findByName(String name) throws SQLException{
        String sql = "SELECT id, name, created_at FROM rooms WHERE name = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, name);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    return new Room(
                            resultSet.getInt("id"),
                            resultSet.getString("name"),
                            resultSet.getTimestamp("created_at").toLocalDateTime()
                    );
                }
                return null;
            }
        }
    }

    public Room create(String name) throws SQLException{
        String sql = "INSERT INTO rooms (name) VALUES (?)";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setString(1, name);
            preparedStatement.executeUpdate();
            return findByName(name);
        }
    }

    public Room findOrCreate(String name) throws SQLException{
        Room room = findByName(name);
        if (room != null){
            return room;
        }
        try{
            return create(name);
        } catch (SQLIntegrityConstraintViolationException e){
            return findByName(name);
        }
    }

    public List<Room> findAll() throws SQLException{
        String sql = "SELECT id, name, created_at FROM rooms ORDER BY name ASC";
        List<Room> rooms = new ArrayList<>();
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()){
            while (resultSet.next()){
                rooms.add(new Room(
                        resultSet.getInt("id"), resultSet.getString("name"),
                        resultSet.getTimestamp("created_at").toLocalDateTime()
                ));
            }
        }
        return rooms;
    }
}