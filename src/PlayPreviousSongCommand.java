import lib.App;
import lib.Command;
import lib.CommandResult;
import lib.audio.AudioPlayer;

import java.util.List;

public class PlayPreviousSongCommand implements Command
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
                .playPreviousSong();
        return CommandResult.success();
    }
}
