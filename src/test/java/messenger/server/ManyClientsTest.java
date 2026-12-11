package messenger.server;

import messenger.db.Database;
import messenger.db.MessageDao;
import messenger.db.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

class ManyClientsTest{
    private static final int PORT = 5555;
    private static final int CLIENTS = 10;
    private static final int MESSAGES_PER_CLIENT = 100;
    private static final int TOTAL_MESSAGES = CLIENTS * MESSAGES_PER_CLIENT;

    private Database database;
    private UserDao userDao;
    private MessageDao messageDao;

    @BeforeEach
    void setUp() throws Exception{
        database = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "password");
        userDao = new UserDao(database);
        messageDao = new MessageDao(database);

        try (Connection connection = database.getConnection();
             Statement statement = connection.createStatement()){
            statement.executeUpdate("DELETE FROM messages");
            statement.executeUpdate("DELETE FROM users");
            statement.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void testManyClients() throws Exception{
        Thread thread = new Thread(new Runnable(){
            @Override
            public void run(){
                try{
                    new ChatServer(PORT, database).start();
                } catch (IOException ignored){
                }
            }
        });
        thread.setDaemon(true);
        thread.start();

        Thread.sleep(300);

        for (int i = 0; i < CLIENTS; i++){
            userDao.register("user" + i, "pass123");
        }

        List<Socket> sockets = new ArrayList<>();
        List<BufferedReader> readers = new ArrayList<>();
        List<PrintWriter> writers = new ArrayList<>();

        try{
            for (int i = 0; i < CLIENTS; i++){
                Socket socket = new Socket("localhost", PORT);
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);

                printWriter.println("LOGIN user" + i + " pass123");
                String response = bufferedReader.readLine();
                if (response == null || !response.startsWith("OK Welcome user" + i)){
                    throw new RuntimeException("Unexpected login response: " + response);
                }

                sockets.add(socket);
                readers.add(bufferedReader);
                writers.add(printWriter);
            }

            int[] receivedCounts = new int[CLIENTS];
            List<Thread> readerThreads = new ArrayList<>();

            for (int i = 0; i < CLIENTS; i++){
                final int index = i;
                final BufferedReader bufferedReader = readers.get(index);

                Thread thread1 = new Thread(new Runnable(){
                    @Override
                    public void run(){
                        try{
                            String line;
                            while ((line = bufferedReader.readLine()) != null){
                                if (line.startsWith("MSG ")){
                                    receivedCounts[index]++;
                                    if (receivedCounts[index] == TOTAL_MESSAGES){
                                        break;
                                    }
                                }
                            }
                        } catch (IOException ignored){
                        }
                    }
                });
                thread1.setDaemon(true);
                readerThreads.add(thread1);
                thread1.start();
            }

            List<Thread> senderThreads = new ArrayList<>();

            for (int i = 0; i < CLIENTS; i++){
                final int idx = i;
                final PrintWriter printWriter = writers.get(idx);

                Thread thread2 = new Thread(new Runnable(){
                    @Override
                    public void run(){
                        for (int m = 0; m < MESSAGES_PER_CLIENT; m++){
                            printWriter.println("MSG message " + m + " from user" + idx);
                        }
                    }
                });
                senderThreads.add(thread2);
            }

            for (Thread thread1 : senderThreads){
                thread1.start();
            }

            for (Thread thread1 : senderThreads){
                thread1.join(10000);
            }

            long deadline = System.currentTimeMillis() + 10000;
            for (Thread thread1 : readerThreads){
                long remaining = deadline - System.currentTimeMillis();
                if (remaining > 0){
                    thread1.join(remaining);
                }
            }

            for (int i = 0; i < CLIENTS; i++){
                if (receivedCounts[i] != TOTAL_MESSAGES){
                    throw new RuntimeException("Client user" + i + " received " + receivedCounts[i] + " messages, expected " + TOTAL_MESSAGES);
                }
            }

            int totalInDb = messageDao.count();
            if (totalInDb != TOTAL_MESSAGES){
                throw new RuntimeException("Expected " + TOTAL_MESSAGES + " messages in database, got " + totalInDb);
            }
        } finally{
            for (Socket socket : sockets){
                try{
                    socket.close();
                } catch (IOException ignored){
                }
            }
        }
    }
}
