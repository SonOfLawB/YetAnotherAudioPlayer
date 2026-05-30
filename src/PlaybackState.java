public class PlaybackState
{
    final long timeRemaining;
    final long totalTimeMS;

    public PlaybackState(long timeRemaining, long totalTimeMS)
    {
        this.timeRemaining = timeRemaining;
        this.totalTimeMS = totalTimeMS;
    }
}
