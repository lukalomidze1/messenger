# Messenger

A console-based chat server and client written in Java 25. Multiple users can connect to the server over TCP sockets, register and log in, chat in rooms, and send private messages. Users, rooms, and messages are stored in MySQL.

## How to Run

1. Run `sql/schema.sql` in MySQL Workbench to create the `messenger` and `messenger_test` databases.
2. Check the MySQL username and password in `ChatServer.java` (and the test classes if running tests).
3. Start `ChatServer` once. It listens on port `5000` and prints `Server started on port 5000`.
4. In IntelliJ IDEA, enable multiple instances for `ChatClient`:
   Run dropdown -> **Edit Configurations** -> `ChatClient` -> **Modify options** -> **Allow multiple instances**.
5. Run `ChatClient` in multiple tabs to connect different users.

To run the tests:
```bash
mvn test
```

## Commands

| Command | Description | When |
| --- | --- | --- |
| `REGISTER <username> <password>` | Create a new account | Before login |
| `LOGIN <username> <password>` | Log in and enter `general` | Before login |
| `MSG <text>` | Send a message to everyone in your current room | After login |
| `HISTORY` | Show the last 20 messages in your current room | After login |
| `USERS` | List all online users and their current rooms | After login |
| `JOIN <room>` | Switch to a room (creates it if it does not exist) | After login |
| `ROOMS` | List all existing rooms | After login |
| `W <username> <text>` | Send a private message to an online user | After login |
| `QUIT` | Disconnect and exit | Any time |

## Screenshots

![Screenshot 1](docs/screenshot-1.png)

![Screenshot 2](docs/screenshot-2.png)
