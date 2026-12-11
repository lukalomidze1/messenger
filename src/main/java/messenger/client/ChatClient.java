package messenger.client;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient{
    public static void main(String[] args){
        try (
                Socket socket = new Socket("localhost", 5000);
                BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter printWriter = new PrintWriter(socket.getOutputStream(), true);
                BufferedReader bufferedReader1 = new BufferedReader(new InputStreamReader(System.in))
        ){
            System.out.println("Connected to localhost:5000");
            Thread thread = new Thread(new ServerListener(bufferedReader));
            thread.start();

            String line;
            while ((line = bufferedReader1.readLine()) != null){
                printWriter.println(line);
                if (line.trim().equalsIgnoreCase("QUIT")){
                    try{
                        thread.join(2000);
                    } catch (InterruptedException ignored){
                    }
                    break;
                }
            }
        } catch (IOException e){
            System.out.println("Cannot connect to localhost:5000. Is the server running?");
        }
    }
}