package lib;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class SongRegistry
{
    private final Map<UUID, SongMetadata> songMetadataMap = new HashMap<>();
    private final Map<String, UUID> songNameToIdMap = new HashMap<>();


    public void registerSong(SongMetadata songMetadata)
    {
        songNameToIdMap.put(songMetadata.songName(), songMetadata.ID());
        songMetadataMap.put(songMetadata.ID(), songMetadata);
    }

    public SongMetadata getSongMetadata(UUID songId)
    {
        return songMetadataMap
                .get(songId);
    }

    public UUID getSongIdByName(String name)
    {
        return songNameToIdMap
                .get(name);
    }

    public Set<Map.Entry<UUID, SongMetadata>> getAllSongEntries()
    {
        return songMetadataMap.entrySet();
    }

    public Set<String> getAllSongNames()
    {
        return songNameToIdMap.keySet();
    }


}
