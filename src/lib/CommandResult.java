package lib;

public class CommandResult
{
    Object attachedData;
    CommandResultType type;

    public CommandResult(Object attachedData, CommandResultType type)
    {
        this.attachedData = attachedData;
        this.type = type;
    }

    public CommandResult(CommandResultType type)
    {
        this.type = type;
    }

    public static CommandResult error(String message)
    {
        return new CommandResult(message, CommandResultType.ERROR);
    }

    public static CommandResult success()
    {
        return new CommandResult(CommandResultType.PASS);
    }
    public static CommandResult fail(String message)
    {
        return new CommandResult(message, CommandResultType.FAIL);
    }

    public static enum CommandResultType
    {
        PASS,
        FAIL,
        ERROR
    }
}
