import lib.App;
import lib.Command;
import lib.CommandResult;

import java.util.List;

public class ListCommand implements Command
{
    @Override
    public String commandDescription()
    {
        return "";
    }

    @Override
    public CommandResult onCommand(App app, List<String> args)
    {
        app
                .getSongRegistry().getAllSongNames()
                .forEach(System.out::println);

        return CommandResult.success();
    }
}
