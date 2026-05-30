package smdf;

import java.io.IOException;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;

public class SMDFReader
{
    InputStream inputStream;

    public SMDFReader(InputStream inputStream)
    {
        this.inputStream = inputStream;
    }

    public int readNumber()
    {
        if (read() != 'n')
            // @TODO: Add error
            throw new RuntimeException("");

        StringBuilder numberBuilder = new StringBuilder();

        int read = read();
        while (read != 'n')
        {
            if (!Character.isDigit(read))
                // @TODO: Add error
                throw new RuntimeException(" number");
            numberBuilder.append((char) read);
            read = read();
        }

        return Integer.parseInt(numberBuilder.toString());
    }

    public String readString()
    {
        if (read() != 's')
            throw new RuntimeException("");

        int stringLength = readNumber();

        byte[] stringData;
        try
        {
            stringData = inputStream.readNBytes(stringLength);
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

        return new String(stringData);
    }

    public boolean readBoolean(boolean value)
    {
        if (read() != 'b')
            throw new RuntimeException("");

        return readNumber() == '1';
    }

    public <T extends SMDFSerializer<T>> List<T> readList(SMDFSerializer<T> serializer)
    {
        if (read() != 'l')
            throw new RuntimeException("");
        int listSize = readNumber();

        List<T> list = new ArrayList<>();

        for (int i = 0; i < listSize; i++)
        {
            list
                    .add(serializer.fromSMDFReader(this)
                    );
        }

        return list;
    }

    private char read()
    {
        try
        {
            return (char) inputStream.read();
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }
}
