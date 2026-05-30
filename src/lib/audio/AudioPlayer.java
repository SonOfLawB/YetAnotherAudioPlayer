package lib.audio;

import lib.SongMetadata;
import lib.SongRegistry;

import java.io.File;
import java.nio.file.Path;
import java.util.LinkedList;
import java.util.Queue;
import java.util.Stack;
import java.util.UUID;

public class AudioPlayer
{
    AudioIOHandler audioIOHandler;
    SongRegistry songRegistry;
    private boolean isPlaying = false;

    private long lastAudioResumptionTimeMS = 0;
    private long totalTimePlayedMS = 0;
    private long songLengthMS = 0;

    UUID currentSongId;
    Stack<UUID> previousPlayedSongs = new Stack<>();
    Queue<UUID> songQueue = new LinkedList<>();

    public AudioPlayer(SongRegistry songRegistry)
    {
        audioIOHandler = new AudioIOHandler();
        audioIOHandler.startThread();
        this.songRegistry = songRegistry;

        audioIOHandler.setAudioPlaybackFinishedCallback(() -> {
            currentSongId = null;

            if (songQueue.isEmpty())
            {
                isPlaying = false;
                audioIOHandler.setShouldExecuteIO(false);
                return;
            }

            playSong(songQueue.poll());
        });
    }


    public void playSong(UUID uuid)
    {
        if (currentSongId != null)
        {
            songQueue.add(uuid);
            return;
        }
        currentSongId = uuid;
        playSongNow(currentSongId);
    }

    public void playSongNow(UUID currentSongId)
    {
        isPlaying = true;

        SongMetadata songMetadata = songRegistry.getSongMetadata(currentSongId);
        File file = Path.of(songMetadata.absoluteFilePath())
                .toFile();

        songLengthMS = audioIOHandler
                .loadAudioFile(file);

        audioIOHandler.setShouldExecuteIO(true);
        lastAudioResumptionTimeMS = System.currentTimeMillis();
    }

    public void playPreviousSong()
    {
        if (previousPlayedSongs.isEmpty())
            return;
        playSongNow(previousPlayedSongs.pop());
    }

    public void pauseSong()
    {
        isPlaying = false;
        audioIOHandler.setShouldExecuteIO(false);
        totalTimePlayedMS += System.currentTimeMillis() - lastAudioResumptionTimeMS;
    }


    public long getTotalTimePlayedMS()
    {
        return totalTimePlayedMS;
    }

    public long getSongLengthMS()
    {
        return songLengthMS;
    }

    public boolean isPlaying()
    {
        return isPlaying;
    }

    public void setPlaying(boolean playing)
    {
        isPlaying = playing;
    }

    public UUID getCurrentSongId()
    {
        return currentSongId;
    }
}
