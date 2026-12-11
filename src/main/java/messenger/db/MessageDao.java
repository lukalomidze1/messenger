package messenger.db;

import messenger.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class MessageDao{
    private Database db;

    public MessageDao(Database db){
        this.db = db;
    }

    public Message saveRoomMessage(int senderId, int roomId, String text) throws SQLException{
        String sql = "INSERT INTO messages (sender_id, room_id, receiver_id, text) VALUES (?, ?, NULL, ?)";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setInt(1, senderId);
            preparedStatement.setInt(2, roomId);
            preparedStatement.setString(3, text);
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()){
                if (resultSet.next()){
                    return findById(resultSet.getInt(1));
                }
            }
            throw new SQLException("Failed to retrieve generated message id");
        }
    }

    public Message savePrivateMessage(int senderId, int receiverId, String text) throws SQLException{
        String sql = "INSERT INTO messages (sender_id, room_id, receiver_id, text) VALUES (?, NULL, ?, ?)";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setInt(1, senderId);
            preparedStatement.setInt(2, receiverId);
            preparedStatement.setString(3, text);
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()){
                if (resultSet.next()){
                    return findById(resultSet.getInt(1));
                }
            }
            throw new SQLException("Failed to retrieve generated message id");
        }
    }

    public Message findById(int id) throws SQLException{
        String sql = "SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at " +
                "FROM messages m JOIN users u ON m.sender_id = u.id WHERE m.id = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    return new Message(
                            resultSet.getInt("id"),
                            resultSet.getInt("sender_id"),
                            resultSet.getString("sender_name"),
                            resultSet.getObject("room_id", Integer.class),
                            resultSet.getObject("receiver_id", Integer.class),
                            resultSet.getString("text"),
                            resultSet.getTimestamp("sent_at").toLocalDateTime()
                    );
                }
                return null;
            }
        }
    }

    public List<Message> findLastInRoom(int roomId, int limit) throws SQLException{
        String sql = "SELECT m.id, m.sender_id, u.username AS sender_name, m.room_id, m.receiver_id, m.text, m.sent_at " +
                "FROM messages m JOIN users u ON m.sender_id = u.id " +
                "WHERE m.room_id = ? ORDER BY m.id DESC LIMIT ?";
        List<Message> messages = new ArrayList<>();
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, roomId);
            preparedStatement.setInt(2, limit);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                while (resultSet.next()){
                    messages.add(new Message(
                            resultSet.getInt("id"), resultSet.getInt("sender_id"), resultSet.getString("sender_name"),
                            resultSet.getObject("room_id", Integer.class), resultSet.getObject("receiver_id", Integer.class),
                            resultSet.getString("text"), resultSet.getTimestamp("sent_at").toLocalDateTime()
                    ));
                }
            }
        }
        List<Message> ordered = new ArrayList<>();
        for (int i = messages.size() - 1; i >= 0; i--){
            ordered.add(messages.get(i));
        }
        return ordered;
    }

    public int count() throws SQLException{
        String sql = "SELECT COUNT(*) FROM messages";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql);
             ResultSet resultSet = preparedStatement.executeQuery()){
            resultSet.next();
            return resultSet.getInt(1);
        }
    }
}