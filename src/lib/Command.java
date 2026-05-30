package lib;

import java.util.List;

public interface Command
{
    String commandDescription();
    CommandResult onCommand(App app, List<String> args);
}
