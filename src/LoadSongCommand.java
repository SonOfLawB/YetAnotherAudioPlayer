import lib.App;
import lib.Command;
import lib.CommandResult;
import lib.SongMetadata;

import java.io.*;
import java.nio.file.*;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public class LoadSongCommand implements Command
{
    @Override
    public String commandDescription()
    {
        return "load [directory_path]";
    }

    @Override
    public CommandResult onCommand(App app, List<String> args)
    {
        String songPath = args.getFirst();

        File sourceSongFile = Path
                .of(songPath)
                .toFile();

        boolean isWavFile = sourceSongFile
                .getName()
                .endsWith(".wav");

        if (!isWavFile)
        {
            return CommandResult.fail("Only .wav files are accepted!");
        }

        UUID randomSongFileUUID = UUID.randomUUID();

        Path fileDataPath = app
                .getDataDirectoryPath()
                .resolve(randomSongFileUUID + ".wav");

        File copyFile = fileDataPath
                .toFile();

        try
        {
            copyFile
                    .createNewFile();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }


        try
        {
            FileInputStream fileInputStream = new FileInputStream(sourceSongFile);
            FileOutputStream fileOutputStream = new FileOutputStream(copyFile);

            byte[] buffer = new byte[1024];

            while (true)
            {
                int amountRead = fileInputStream.read(buffer);

                if (amountRead == -1)
                    break;

                fileOutputStream.write(buffer, 0, amountRead);
            }

            fileInputStream.close();
            fileOutputStream.close();

        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }


        Scanner scanner = new Scanner(System.in);

        System.out.print("Enter song name: ");
        String songName = scanner.nextLine();
        System.out.print("Enter artist name: ");
        String artistName = scanner.nextLine();

        SongMetadata songMetadata = new SongMetadata(
                fileDataPath.toAbsolutePath().toString(),
                songName,
                artistName,
                UUID.randomUUID()
        );

        app
                .getSongRegistry()
                .registerSong(songMetadata);

        return CommandResult.success();
    }
}
