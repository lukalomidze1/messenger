package messenger.server;

import messenger.exception.InvalidCommandException;

import java.util.ArrayList;
import java.util.List;

public class CommandParser{

    public Command parse(String line) throws InvalidCommandException{
        if (line == null || line.trim().isEmpty()){
            throw new InvalidCommandException("Empty command");
        }

        String trimmed = line.trim();
        int spaceIndex = findFirstWhitespace(trimmed);
        String name;
        String rest;
        if (spaceIndex == -1){
            name = trimmed.toUpperCase();
            rest = "";
        } else{
            name = trimmed.substring(0, spaceIndex).toUpperCase();
            rest = trimmed.substring(spaceIndex).trim();
        }

        if (name.equals("REGISTER") || name.equals("LOGIN")){
            List<String> parts = splitWords(rest);
            if (parts.size() != 2){
                throw new InvalidCommandException("Usage: " + name + " <username> <password>");
            }
            return new Command(name, parts);
        } else if (name.equals("MSG")){
            if (rest.isEmpty()){
                throw new InvalidCommandException("Usage: MSG <text>");
            }
            List<String> args = new ArrayList<>();
            args.add(rest);
            return new Command(name, args);
        } else if (name.equals("W")){
            int splitIndex = findFirstWhitespace(rest);
            if (splitIndex == -1){
                throw new InvalidCommandException("Usage: W <username> <text>");
            }
            String target = rest.substring(0, splitIndex);
            String messageText = rest.substring(splitIndex).trim();
            if (target.isEmpty() || messageText.isEmpty()){
                throw new InvalidCommandException("Usage: W <username> <text>");
            }
            List<String> args = new ArrayList<>();
            args.add(target);
            args.add(messageText);
            return new Command(name, args);
        } else if (name.equals("JOIN")){
            List<String> parts = splitWords(rest);
            if (parts.size() != 1){
                throw new InvalidCommandException("Usage: JOIN <room>");
            }
            return new Command(name, parts);
        } else if (name.equals("HISTORY") || name.equals("USERS") || name.equals("ROOMS") || name.equals("QUIT")){
            if (!rest.isEmpty()){
                throw new InvalidCommandException("Usage: " + name);
            }
            return new Command(name, new ArrayList<>());
        } else{
            throw new InvalidCommandException("Unknown command: " + name);
        }
    }

    private int findFirstWhitespace(String text){
        for (int i = 0; i < text.length(); i++){
            if (Character.isWhitespace(text.charAt(i))){
                return i;
            }
        }
        return -1;
    }

    private List<String> splitWords(String text){
        List<String> words = new ArrayList<>();
        int i = 0;
        while (i < text.length()){
            while (i < text.length() && Character.isWhitespace(text.charAt(i))){
                i++;
            }
            int start = i;
            while (i < text.length() && !Character.isWhitespace(text.charAt(i))){
                i++;
            }
            if (start < i){
                words.add(text.substring(start, i));
            }
        }
        return words;
    }
}