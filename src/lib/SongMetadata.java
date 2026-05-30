package lib;

import smdf.SMDFReader;
import smdf.SMDFSerializer;
import smdf.SMDFWriter;

import java.util.UUID;

public record SongMetadata(String absoluteFilePath, String songName, String songArtist,
        UUID ID
)
{
    public static class Serializer implements SMDFSerializer<SongMetadata>
    {

        @Override
        public SongMetadata fromSMDFReader(SMDFReader reader)
        {
            String songName = reader.readString();
            String artistName = reader.readString();
            String audioFilePath = reader.readString();
            String audioUUID = reader.readString();
            return new SongMetadata(audioFilePath, songName, artistName, UUID.fromString(audioUUID));
        }

        @Override
        public void toSMDFWriter(SongMetadata obj, SMDFWriter writer)
        {
            writer.writeString(obj.songName());
            writer.writeString(obj.songArtist());
            writer.writeString(obj.absoluteFilePath());
            writer.writeString(obj.ID().toString());
        }
    }
}
