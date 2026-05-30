package smdf;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

public class SMDFWriter
{
    private final OutputStream outputStream;

    public SMDFWriter(OutputStream outputStream)
    {
        this.outputStream = outputStream;
    }


    public void writeNumber(int value)
    {
        try
        {
            outputStream.write('n');
            outputStream.write(String.valueOf(value).getBytes(StandardCharsets.UTF_8));
            outputStream.write('n');
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    public void writeString(String value)
    {
        try
        {
            outputStream.write('s');
            writeNumber(value.length());
            outputStream.write(value.getBytes(StandardCharsets.UTF_8));
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

    }

    public void writeBoolean(boolean value)
    {
        try
        {
            outputStream.write('b');
            outputStream.write(value ? '1' : '0');
        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }
    }

    public <T> void writeList(SMDFSerializer<T> serializer, List<T> objectList)
    {
        try
        {
            outputStream.write('l');

            writeNumber(objectList.size());

            for (T t : objectList)
            {
                writeString(t.toString());
            }

        } catch (IOException e)
        {
            throw new RuntimeException(e);
        }

    }

}
