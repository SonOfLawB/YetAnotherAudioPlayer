import lib.App;
import lib.SongRegistry;
import lib.audio.AudioIOHandler;
import lib.Command;
import lib.CommandResult;
import lib.audio.AudioPlayer;

import java.util.List;

public class GetStatusCommand implements Command
{
    @Override
    public String commandDescription()
    {
        return "";
    }

    @Override
    public CommandResult onCommand(App app, List<String> args)
    {
        AudioPlayer audioPlayer = app
                .getAudioPlayer();
        SongRegistry songRegistry = app.getSongRegistry();

        if (audioPlayer.getCurrentSongId() == null)
        {
            System.out.println("Playing nothing");
            return CommandResult.success();
        }

        long playedTimeMS =  audioPlayer.getTotalTimePlayedMS();
        long totalPlayTimeMS = audioPlayer.getSongLengthMS();

        int secondsPlayed = Math.toIntExact((playedTimeMS % 60_000) / 1000);
        int minutesPlayed = Math.toIntExact((playedTimeMS) / 60_000);

        int totalMinutes = Math.toIntExact((totalPlayTimeMS / 60_000));

        int totalSeconds = Math.toIntExact((totalPlayTimeMS % 60_000) / 1000);

        String songName = songRegistry
                .getSongMetadata(audioPlayer.getCurrentSongId())
                .songName();

        if (!audioPlayer.isPlaying())
        {
            System.out.printf(
                    "%s: %d:%d%d/%d:%d%d paused %n",
                    songName,
                    minutesPlayed,
                    secondsPlayed / 10,
                    secondsPlayed % 10,
                    totalMinutes,
                    totalSeconds / 10,
                    totalSeconds % 10
            );
            return CommandResult.success();
        }


        System.out.printf(
                "%s: %d:%d%d/%d:%d%d playing %n",
                songName,
                minutesPlayed,
                secondsPlayed / 10,
                secondsPlayed % 10,
                totalMinutes,
                totalSeconds / 10,
                totalSeconds % 10
        );

        return CommandResult.success();
    }
}
