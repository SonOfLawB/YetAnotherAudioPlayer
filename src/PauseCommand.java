import lib.App;
import lib.Command;
import lib.CommandResult;

import java.util.List;

public class PauseCommand implements Command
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
                .getAudioPlayer()
                .pauseSong();

        return CommandResult.success();
    }
}
