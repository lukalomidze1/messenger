package messenger.server;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class ChatServiceTest{
    private ChatService chatService;

    private static class FakeRecipient implements Recipient{
        private final String username;
        private final String room;
        private final List<String> received = new ArrayList<>();

        FakeRecipient(String username, String room){
            this.username = username;
            this.room = room;
        }

        @Override
        public String getUsername(){
            return username;
        }

        @Override
        public String getCurrentRoom(){
            return room;
        }

        @Override
        public void send(String line){
            received.add(line);
        }
    }

    @BeforeEach
    void setUp(){
        chatService = new ChatService();
    }

    @Test
    void testAddOnline(){
        FakeRecipient fakeRecipient1 = new FakeRecipient("luka", "general");
        FakeRecipient fakeRecipient2 = new FakeRecipient("luka", "general");

        if (!chatService.addOnline(fakeRecipient1)){
            throw new RuntimeException("First addOnline should return true");
        }
        if (chatService.addOnline(fakeRecipient2)){
            throw new RuntimeException("Second addOnline with same name should return false");
        }
        if (!chatService.isOnline("luka")){
            throw new RuntimeException("luka should be online");
        }

        chatService.removeOnline("luka");
        if (chatService.isOnline("luka")){
            throw new RuntimeException("luka should be offline after removeOnline");
        }
    }

    @Test
    void testBroadcastToRoom(){
        FakeRecipient fakeRecipient1 = new FakeRecipient("luka", "general");
        FakeRecipient fakeRecipient2 = new FakeRecipient("nino", "general");
        FakeRecipient fakeRecipient3 = new FakeRecipient("gio", "games");

        chatService.addOnline(fakeRecipient1);
        chatService.addOnline(fakeRecipient2);
        chatService.addOnline(fakeRecipient3);

        chatService.broadcastToRoom("general", "INFO luka joined general", "luka");

        if (!fakeRecipient1.received.isEmpty()){
            throw new RuntimeException("Excluded user should not receive broadcast");
        }
        if (!fakeRecipient2.received.equals(List.of("INFO luka joined general"))){
            throw new RuntimeException("Other user in room should receive broadcast");
        }
        if (!fakeRecipient3.received.isEmpty()){
            throw new RuntimeException("User in another room should not receive broadcast");
        }
        if (chatService.countInRoom("general") != 2 || chatService.countInRoom("games") != 1){
            throw new RuntimeException("Wrong room counts");
        }
    }

    @Test
    void testSendPrivate(){
        FakeRecipient fakeRecipient = new FakeRecipient("nino", "games");
        chatService.addOnline(fakeRecipient);

        if (!chatService.sendPrivate("nino", "PRIVATE [14:07] luka: hi")){
            throw new RuntimeException("sendPrivate to online user should return true");
        }
        if (!fakeRecipient.received.equals(List.of("PRIVATE [14:07] luka: hi"))){
            throw new RuntimeException("Receiver did not get private message");
        }
        if (chatService.sendPrivate("gio", "PRIVATE [14:07] luka: hi")){
            throw new RuntimeException("sendPrivate to offline user should return false");
        }
    }

    @Test
    void testOnlineUsers(){
        chatService.addOnline(new FakeRecipient("nino", "games"));
        chatService.addOnline(new FakeRecipient("luka", "general"));
        chatService.addOnline(new FakeRecipient("gio", "general"));

        List<String> list = chatService.onlineUsers();
        if (!list.equals(Arrays.asList("gio (general)", "luka (general)", "nino (games)"))){
            throw new RuntimeException("onlineUsers is not sorted properly");
        }

        list.clear();
        if (chatService.onlineUsers().size() != 3){
            throw new RuntimeException("Changing returned list should not affect service");
        }
    }
}