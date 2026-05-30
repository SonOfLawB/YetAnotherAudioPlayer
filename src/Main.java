import lib.App;
import lib.Command;

void main()
{
    System.out.println("Locating data directory");

    Path executingDirectory = Path.of(System.getProperty("user.dir"));

    Path dataDirectoryPath = executingDirectory.resolve("data");

    File dataDirectory = dataDirectoryPath
            .toFile();

    if (!dataDirectory.exists())
    {
        boolean dataDirectoryCreationResult = dataDirectory
                .mkdir();

        if (!dataDirectoryCreationResult)
        {
            System.out.println("Could not find or create data directory");
            System
                    .exit(1);
            return;
        }
    }

    System.out.println("Data directory located at " + dataDirectoryPath);

    App app = new App(dataDirectoryPath);
    app.deserializeLocalRegistry();

    app.registerCommand("load", new LoadSongCommand());
    app.registerCommand("play", new PlayCommand());
    app.registerCommand("list", new ListCommand());
    app.registerCommand("pause", new PauseCommand());
    app.registerCommand("back", new PlayPreviousSongCommand());
    app.registerCommand("status", new GetStatusCommand());

    Scanner scanner = new Scanner(System.in);

    while (true)
    {
        System.out.println(app.getCommandMap().keySet());
        String input = scanner.nextLine();
        List<String> parts = new ArrayList<>(List.of(input.split(" ")));
        String command = parts.removeFirst();
        if (Objects.equals(command, "exit"))
        {
            app.exit();
            break;
        }
        Command c = app.getCommand(command);
        app.executeCommand(c, parts);
    }
    
}