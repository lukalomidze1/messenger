package messenger.server;

import messenger.exception.InvalidCommandException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Arrays;

class CommandParserTest{
    private CommandParser commandParser;

    @BeforeEach
    void setUp(){
        commandParser = new CommandParser();
    }

    @Test
    void testRegisterAndLogin() throws Exception{
        Command command1 = commandParser.parse("REGISTER luka 1234");
        if (!command1.getName().equals("REGISTER")){
            throw new RuntimeException("Expected REGISTER");
        }
        if (!command1.getArgs().equals(Arrays.asList("luka", "1234"))){
            throw new RuntimeException("Wrong args for REGISTER");
        }

        Command command2 = commandParser.parse("  login   nino   secret  ");
        if (!command2.getName().equals("LOGIN")){
            throw new RuntimeException("Expected LOGIN");
        }
        if (!command2.getArgs().equals(Arrays.asList("nino", "secret"))){
            throw new RuntimeException("Wrong args for LOGIN");
        }
    }

    @Test
    void testMsgAndWhisper() throws Exception{
        Command command1 = commandParser.parse("MSG hello everyone here");
        if (!command1.getName().equals("MSG")){
            throw new RuntimeException("Expected MSG");
        }
        if (!command1.getArg(0).equals("hello everyone here")){
            throw new RuntimeException("MSG did not keep spaces");
        }

        Command command2 = commandParser.parse("w nino come to games!");
        if (!command2.getName().equals("W")){
            throw new RuntimeException("Expected W");
        }
        if (!command2.getArgs().equals(Arrays.asList("nino", "come to games!"))){
            throw new RuntimeException("W did not keep spaces");
        }
    }

    @Test
    void testJoinAndSimpleCommands() throws Exception{
        Command command = commandParser.parse("JOIN games");
        if (!command.getName().equals("JOIN") || !command.getArg(0).equals("games")){
            throw new RuntimeException("Wrong JOIN parse");
        }

        if (!commandParser.parse("HISTORY").getName().equals("HISTORY")){
            throw new RuntimeException("Wrong HISTORY parse");
        }
        if (!commandParser.parse("USERS").getName().equals("USERS")){
            throw new RuntimeException("Wrong USERS parse");
        }
        if (!commandParser.parse("ROOMS").getName().equals("ROOMS")){
            throw new RuntimeException("Wrong ROOMS parse");
        }
        if (!commandParser.parse("QUIT").getName().equals("QUIT")){
            throw new RuntimeException("Wrong QUIT parse");
        }
    }

    @Test
    void testInvalidCommands(){
        String[] badLines ={
                null,
                "   ",
                "HELLO",
                "REGISTER luka",
                "LOGIN a b c",
                "MSG   ",
                "W nino",
                "JOIN",
                "JOIN a b",
                "HISTORY 10",
                "USERS extra",
                "ROOMS extra",
                "QUIT now"
        };

        for (String line : badLines){
            boolean threw = false;
            try{
                commandParser.parse(line);
            } catch (InvalidCommandException e){
                threw = true;
            }
            if (!threw){
                throw new RuntimeException("Expected InvalidCommandException for: " + line);
            }
        }
    }
}