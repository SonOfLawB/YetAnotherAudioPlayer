package lib.audio;

import javax.sound.sampled.*;
import java.io.*;

public class AudioIOHandler implements Runnable
{
    private static final int framesToBuffer = 512;

    private Thread thread;
    private byte[] audioBuffer;

    private AudioInputStream inputStream;
    private SourceDataLine outputLine;
    private AudioFormat audioFormat;

    private boolean running = false;
    private boolean shouldExecuteIO = false;

    AudioPlaybackStopped audioPlaybackStoppedCallback;

    public long loadAudioFile(File file)
    {
        BufferedInputStream bufferedInputStream;
        try
        {
            bufferedInputStream = new BufferedInputStream(new FileInputStream(file));
        } catch (FileNotFoundException e)
        {
            throw new RuntimeException(e);
        }

        try
        {
            inputStream = AudioSystem.getAudioInputStream(bufferedInputStream);
        } catch (UnsupportedAudioFileException | IOException e)
        {
            throw new RuntimeException(e);
        }

        audioFormat = inputStream.getFormat();
        DataLine.Info info = new DataLine.Info(SourceDataLine.class, audioFormat);

        float frameRate = audioFormat.getFrameRate();
        float fullSecondFrameSize = frameRate * audioFormat.getFrameSize();
        long fileSize = file.length();


        try
        {
            outputLine = (SourceDataLine) AudioSystem.getLine(info);
        } catch (LineUnavailableException e)
        {
            throw new RuntimeException(e);
        }
        try
        {
            outputLine.open(audioFormat);
        } catch (LineUnavailableException e)
        {
            throw new RuntimeException(e);
        }

        outputLine.addLineListener((event) ->
        {
            if (event.getType() != LineEvent.Type.STOP)
                return;

            audioPlaybackStoppedCallback.onPlaybackFinished();
        });

        audioBuffer = new byte[framesToBuffer * audioFormat.getFrameSize()];

        outputLine.start();
        return (long) ((fileSize / fullSecondFrameSize) * 1000);
    }

    @Override
    public void run()
    {

        while (running)
        {
            if (!shouldExecuteIO)
            {
                Thread.onSpinWait();
                continue;
            }


            while (shouldExecuteIO)
            {
                int bytesRead = 0;
                try
                {
                    bytesRead = inputStream.read(audioBuffer);
                } catch (IOException e)
                {
                    throw new RuntimeException(e);
                }

                if (bytesRead == -1)
                    break;

                outputLine.write(audioBuffer, 0, bytesRead);
            }

        }
    }


    public void startThread()
    {
        if (running)
            return;

        thread = new Thread(this);
        running = true;
        thread.start();
    }

    public void stopThread()
    {
        if (!running)
            return;

        running = false;


        try
        {
            thread.join();
        } catch (InterruptedException e)
        {
            throw new RuntimeException(e);
        }

    }


    public boolean isShouldExecuteIO()
    {
        return shouldExecuteIO;
    }

    public void setShouldExecuteIO(boolean shouldExecuteIO)
    {
        this.shouldExecuteIO = shouldExecuteIO;
    }


    public void setAudioPlaybackFinishedCallback(AudioPlaybackStopped audioPlaybackStoppedCallback)
    {
        this.audioPlaybackStoppedCallback = audioPlaybackStoppedCallback;
    }
}
