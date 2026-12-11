package messenger.server;

import java.util.ArrayList;
import java.util.List;

public class Command{
    private final String name;
    private final List<String> args;

    public Command(String name, List<String> args){
        this.name = name;
        this.args = new ArrayList<>(args);
    }

    public String getName(){
        return name;
    }

    public List<String> getArgs(){
        return new ArrayList<>(args);
    }

    public String getArg(int index){
        return args.get(index);
    }
}