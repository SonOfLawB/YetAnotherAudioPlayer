package lib;

import lib.audio.AudioIOHandler;
import lib.audio.AudioPlayer;
import smdf.SMDFReader;
import smdf.SMDFWriter;

import java.io.*;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class App
{
    Path dataDirectoryPath;

    Map<String, Command> commandMap = new HashMap<>();
    AudioPlayer audioPlayer;
    SongRegistry songRegistry = new SongRegistry();
    Queue<UUID> songQueue = new LinkedList<>();

    public App(Path dataDirectoryPath)
    {
        this.dataDirectoryPath = dataDirectoryPath;
        audioPlayer = new AudioPlayer(songRegistry);
    }


    public void registerCommand(String commandName, Command command)
    {
        commandMap
                .put(commandName, command);
    }

    public Command getCommand(String commandName)
    {
        return commandMap
                .get(commandName);
    }

    public CommandResult executeCommand(Command c, List<String> args)
    {
        return c.onCommand(this, args);
    }


    public Map<String, Command> getCommandMap()
    {
        return commandMap;
    }

    public AudioPlayer getAudioPlayer()
    {
        return audioPlayer;
    }

    public Path getDataDirectoryPath()
    {
        return dataDirectoryPath;
    }

    public SongRegistry getSongRegistry()
    {
        return songRegistry;
    }

    public void serializeRegistry()
    {
        for (Map.Entry<UUID, SongMetadata> allSongEntry : songRegistry.getAllSongEntries())
        {
            Path filePath = getDataDirectoryPath()
                    .resolve(allSongEntry.getKey() + ".smdf");

            File file = filePath.toFile();

            if (file.exists())
                continue;

            try
            {
                file.createNewFile();
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }

            try (FileOutputStream fileOutputStream = new FileOutputStream(file))
            {
                SMDFWriter smdfWriter = new SMDFWriter(fileOutputStream);
                SongMetadata.Serializer serializer = new SongMetadata.Serializer();
                serializer.toSMDFWriter(allSongEntry.getValue(), smdfWriter);
            } catch (IOException e)
            {
                throw new RuntimeException(e);
            }

        }
    }

    public void deserializeLocalRegistry()
    {
        DirectoryStream<Path> fileInputStream;
        try
        {
            fileInputStream = Files.newDirectoryStream(getDataDirectoryPath());
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }


        for (Path filePath : fileInputStream)
        {
            File file = filePath.toFile();

            if (!file.getName().endsWith(".smdf"))
                continue;

            SMDFReader smdfReader;
            try
            {
                smdfReader = new SMDFReader(new FileInputStream(file));

            } catch (FileNotFoundException e)
            {
                throw new RuntimeException(e);
            }

            SongMetadata.Serializer serializer = new SongMetadata.Serializer();
            SongMetadata songMetadata = serializer.fromSMDFReader(smdfReader);

            songRegistry.registerSong(songMetadata);
        }

        try
        {
            fileInputStream.close();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

    }

    public void exit()
    {
        serializeRegistry();
    }

}