import lib.*;
import lib.audio.AudioIOHandler;
import lib.audio.AudioPlayer;

import javax.sound.sampled.LineUnavailableException;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;

public class PlayCommand implements Command
{
    @Override
    public String commandDescription()
    {
        return "";
    }

    @Override
    public CommandResult onCommand(App app, List<String> args)
    {
        AudioPlayer audioPlayer = app.getAudioPlayer();


        if (audioPlayer.getCurrentSongId() != null && !audioPlayer.isPlaying() && args.isEmpty())
        {
            audioPlayer.setPlaying(true);
            return CommandResult.success();
        }

        SongRegistry songRegistry = app.getSongRegistry();

        String nextSongToPlay = args.getFirst();

        UUID songId = songRegistry.getSongIdByName(nextSongToPlay);

        SongMetadata songMetadata = songRegistry.getSongMetadata(songId);

        if (songMetadata == null)
            return CommandResult.fail("Could not find that song to play!");

        audioPlayer.playSong(songId);
        return CommandResult.success();
    }
}
