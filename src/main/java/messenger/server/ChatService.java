package messenger.server;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ChatService{
    private final Map<String, Recipient> online = new HashMap<>();

    public synchronized boolean addOnline(Recipient r){
        String username = r.getUsername();
        if (online.containsKey(username)){
            return false;
        }
        online.put(username, r);
        return true;
    }

    public synchronized void removeOnline(String username){
        online.remove(username);
    }

    public synchronized boolean isOnline(String username){
        return online.containsKey(username);
    }

    public synchronized void broadcastToRoom(String room, String line, String exceptUsername){
        for (Recipient recipient : online.values()){
            if (room.equals(recipient.getCurrentRoom()) && !recipient.getUsername().equals(exceptUsername)){
                recipient.send(line);
            }
        }
    }

    public synchronized boolean sendPrivate(String toUsername, String line){
        Recipient recipient = online.get(toUsername);
        if (recipient == null){
            return false;
        }
        recipient.send(line);
        return true;
    }

    public synchronized int countInRoom(String room){
        int count = 0;
        for (Recipient recipient : online.values()){
            if (room.equals(recipient.getCurrentRoom())){
                count++;
            }
        }
        return count;
    }

    public synchronized List<String> onlineUsers(){
        List<String> result = new ArrayList<>();
        for (Recipient recipient : online.values()){
            result.add(recipient.getUsername() + " (" + recipient.getCurrentRoom() + ")");
        }
        for (int i = 0; i < result.size(); i++){
            for (int j = i + 1; j < result.size(); j++){
                if (result.get(i).compareTo(result.get(j)) > 0){
                    String temp = result.get(i);
                    result.set(i, result.get(j));
                    result.set(j, temp);
                }
            }
        }
        return result;
    }
}