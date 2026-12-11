package messenger.db;

import messenger.exception.UsernameTakenException;
import messenger.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;

public class UserDao{
    private Database db;

    public UserDao(Database db){
        this.db = db;
    }

    public User register(String username, String password) throws SQLException, UsernameTakenException{
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)){
            preparedStatement.setString(1, username);
            preparedStatement.setString(2, password);
            preparedStatement.executeUpdate();

            try (ResultSet resultSet = preparedStatement.getGeneratedKeys()){
                if (resultSet.next()){
                    return findById(resultSet.getInt(1));
                }
            }
            throw new SQLException("Failed to retrieve generated user id");
        } catch (SQLIntegrityConstraintViolationException e){
            throw new UsernameTakenException(username);
        }
    }

    public User findByUsername(String username) throws SQLException{
        String sql = "SELECT id, username, password, created_at FROM users WHERE username = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setString(1, username);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    return new User(
                            resultSet.getInt("id"), resultSet.getString("username"),
                            resultSet.getString("password"), resultSet.getTimestamp("created_at").toLocalDateTime()
                    );
                }
                return null;
            }
        }
    }

    public User findById(int id) throws SQLException{
        String sql = "SELECT id, username, password, created_at FROM users WHERE id = ?";
        try (Connection connection = db.getConnection();
             PreparedStatement preparedStatement = connection.prepareStatement(sql)){
            preparedStatement.setInt(1, id);
            try (ResultSet resultSet = preparedStatement.executeQuery()){
                if (resultSet.next()){
                    return new User(
                            resultSet.getInt("id"), resultSet.getString("username"),
                            resultSet.getString("password"), resultSet.getTimestamp("created_at").toLocalDateTime()
                    );
                }
                return null;
            }
        }
    }

    public User checkLogin(String username, String password) throws SQLException{
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(password)){
            return user;
        }
        return null;
    }
}