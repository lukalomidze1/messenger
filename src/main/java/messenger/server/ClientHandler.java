package messenger.server;

import messenger.db.MessageDao;
import messenger.db.RoomDao;
import messenger.db.UserDao;
import messenger.exception.InvalidCommandException;
import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ClientHandler implements Runnable, Recipient{
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ChatService chat;
    private final UserDao users;
    private final RoomDao rooms;
    private final MessageDao messages;
    private User user;
    private Room currentRoom;

    public ClientHandler(Socket socket, ChatService chat, UserDao users, RoomDao rooms, MessageDao messages) throws IOException{
        this.socket = socket;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
        this.chat = chat;
        this.users = users;
        this.rooms = rooms;
        this.messages = messages;
    }

    @Override
    public void run(){
        CommandParser commandParser = new CommandParser();
        boolean running = true;
        try{
            String line;
            while (running && (line = in.readLine()) != null){
                if (line.trim().isEmpty()){
                    continue;
                }
                try{
                    Command command = commandParser.parse(line);
                    String name = command.getName();

                    if (user == null && !name.equals("REGISTER") && !name.equals("LOGIN") && !name.equals("QUIT")){
                        send("ERROR Please log in first");
                        continue;
                    }

                    switch (name){
                        case "REGISTER" -> handleRegister(command);
                        case "LOGIN" -> handleLogin(command);
                        case "MSG" -> handleMsg(command);
                        case "HISTORY" -> handleHistory(command);
                        case "USERS" -> handleUsers(command);
                        case "JOIN" -> handleJoin(command);
                        case "ROOMS" -> handleRooms(command);
                        case "W" -> handleWhisper(command);
                        case "QUIT" ->{
                            handleQuit(command);
                            running = false;
                        }
                    }
                } catch (InvalidCommandException e){
                    send("ERROR " + e.getMessage());
                } catch (SQLException e){
                    send("ERROR Database error");
                }
            }
        } catch (IOException ignored){}

        logout();
        try{
            socket.close();
        } catch (IOException ignored){
        }
    }

    @Override
    public void send(String line){
        out.println(line);
    }

    @Override
    public String getUsername(){
        if (user == null){
            return null;
        }
        return user.getUsername();
    }

    @Override
    public String getCurrentRoom(){
        if (currentRoom == null){
            return null;
        }
        return currentRoom.getName();
    }

    private void handleRegister(Command c) throws SQLException{
        if (user != null){
            send("ERROR You are already logged in");
            return;
        }
        String username = c.getArg(0);
        String password = c.getArg(1);

        if (!isValidUsername(username)){
            send("ERROR Username must be 3-30 letters, digits or _");
            return;
        }
        if (password.length() < 4){
            send("ERROR Password must be at least 4 characters");
            return;
        }

        try{
            users.register(username, password);
            send("Registered. Please log in.");
        } catch (UsernameTakenException e){
            send("ERROR " + e.getMessage());
        }
    }

    private void handleLogin(Command c) throws SQLException{
        if (user != null){
            send("ERROR You are already logged in");
            return;
        }
        String username = c.getArg(0);
        String password = c.getArg(1);

        User user1 = users.checkLogin(username, password);
        if (user1 == null){
            send("ERROR Wrong username or password");
            return;
        }

        Room room = rooms.findOrCreate("general");
        this.user = user1;
        this.currentRoom = room;

        if (!chat.addOnline(this)){
            this.user = null;
            this.currentRoom = null;
            send("ERROR " + user1.getUsername() + " is already logged in");
            return;
        }

        int count = chat.countInRoom(room.getName());
        send("OK Welcome " + user1.getUsername() + "! You are in " + room.getName() + ". " + count + " online here.");

        for (Message message : messages.findLastInRoom(room.getId(), 20)){
            send("MSG " + message.format());
        }

        chat.broadcastToRoom(room.getName(), "INFO " + user1.getUsername() + " joined " + room.getName(), user1.getUsername());
    }

    private void handleMsg(Command c) throws SQLException{
        String text = c.getArg(0);
        if (text.length() > 500){
            send("ERROR Message is too long (max 500)");
            return;
        }
        Message message = messages.saveRoomMessage(user.getId(), currentRoom.getId(), text);
        chat.broadcastToRoom(currentRoom.getName(), "MSG " + message.format(), null);
    }

    private void handleHistory(Command c) throws SQLException{
        List<Message> list = messages.findLastInRoom(currentRoom.getId(), 20);
        if (list.isEmpty()){
            send("INFO No messages yet");
            return;
        }
        for (Message message : list){
            send("MSG " + message.format());
        }
    }

    private void handleUsers(Command c){
        send("OK Online: " + String.join(", ", chat.onlineUsers()));
    }

    private void handleJoin(Command c) throws SQLException{
        String roomName = c.getArg(0).toLowerCase();
        if (!isValidRoomName(roomName)){
            send("ERROR Room name must be 2-30 letters, digits or -");
            return;
        }
        if (currentRoom.getName().equals(roomName)){
            send("ERROR You are already in " + roomName);
            return;
        }

        Room room = rooms.findOrCreate(roomName);
        String oldRoomName = currentRoom.getName();

        chat.broadcastToRoom(oldRoomName, "INFO " + user.getUsername() + " left " + oldRoomName, user.getUsername());
        currentRoom = room;
        send("OK You are now in " + room.getName());

        for (Message message : messages.findLastInRoom(room.getId(), 20)){
            send("MSG " + message.format());
        }

        chat.broadcastToRoom(room.getName(), "INFO " + user.getUsername() + " joined " + room.getName(), user.getUsername());
    }

    private void handleRooms(Command c) throws SQLException{
        List<Room> allRooms = rooms.findAll();
        List<String> names = new ArrayList<>();
        for (Room room : allRooms){
            names.add(room.getName());
        }
        send("OK Rooms: " + String.join(", ", names));
    }

    private void handleWhisper(Command c) throws SQLException{
        String targetName = c.getArg(0);
        String text = c.getArg(1);

        if (targetName.equals(user.getUsername())){
            send("ERROR You cannot message yourself");
            return;
        }
        if (text.length() > 500){
            send("ERROR Message is too long (max 500)");
            return;
        }

        User user1 = users.findByUsername(targetName);
        if (user1 == null){
            send("ERROR User " + targetName + " not found");
            return;
        }
        if (!chat.isOnline(user1.getUsername())){
            send("ERROR " + user1.getUsername() + " is not online");
            return;
        }

        Message message = messages.savePrivateMessage(user.getId(), user1.getId(), text);
        if (!chat.sendPrivate(user1.getUsername(), "PRIVATE " + message.format())){
            send("ERROR " + user1.getUsername() + " is not online");
            return;
        }
        send("OK Sent to " + user1.getUsername());
    }

    private void handleQuit(Command c){
        send("OK Bye!");
        logout();
    }

    private void logout(){
        if (user == null){
            return;
        }
        String username = user.getUsername();
        String roomName = null;
        if (currentRoom != null){
            roomName = currentRoom.getName();
        }
        user = null;
        currentRoom = null;
        chat.removeOnline(username);
        if (roomName != null){
            chat.broadcastToRoom(roomName, "INFO " + username + " left " + roomName, username);
        }
    }

    private boolean isValidUsername(String username){
        if (username.length() < 3 || username.length() > 30){
            return false;
        }
        for (int i = 0; i < username.length(); i++){
            char ch = username.charAt(i);
            boolean isLetter = (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z');
            boolean isDigit = ch >= '0' && ch <= '9';
            if (!isLetter && !isDigit && ch != '_'){
                return false;
            }
        }
        return true;
    }

    private boolean isValidRoomName(String roomName){
        if (roomName.length() < 2 || roomName.length() > 30){
            return false;
        }
        for (int i = 0; i < roomName.length(); i++){
            char ch = roomName.charAt(i);
            boolean isLetter = ch >= 'a' && ch <= 'z';
            boolean isDigit = ch >= '0' && ch <= '9';
            if (!isLetter && !isDigit && ch != '-'){
                return false;
            }
        }
        return true;
    }
}