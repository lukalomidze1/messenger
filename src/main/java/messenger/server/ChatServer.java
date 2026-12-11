package messenger.server;

import messenger.db.Database;
import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer{
    private final int port;
    private final Database db;

    public ChatServer(int port, Database db){
        this.port = port;
        this.db = db;
    }

    public void start() throws IOException{
        UserDao userDao = new UserDao(db);
        RoomDao roomDao = new RoomDao(db);
        MessageDao messageDao = new MessageDao(db);
        ChatService chatService = new ChatService();

        try (ServerSocket serverSocket = new ServerSocket(port)){
            System.out.println("Server started on port " + port);
            while (true){
                Socket socket = serverSocket.accept();
                Thread thread = new Thread(new ClientHandler(socket, chatService, userDao, roomDao, messageDao));
                thread.start();
            }
        }
    }

    public static void main(String[] args) throws IOException{
        Database database = new Database("jdbc:mysql://localhost:3306/messenger", "root", "password");
        new ChatServer(5000, database).start();
    }
}