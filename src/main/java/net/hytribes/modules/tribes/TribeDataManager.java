package net.hytribes.modules.tribes;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import net.hytribes.HyTribesPlugin;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class TribeDataManager {
    private final Map<UUID, PlayerTribeData> cache = new ConcurrentHashMap<>();
    private final Path file;
    private final Gson gson = new Gson();

    public static class PlayerTribeData {
        public String tribeId;
        public String rankId;
    }

    public TribeDataManager(HyTribesPlugin plugin) {
        this.file = Paths.get("Hytale/UserData/Mods/HyTribes/data/tribes.json");
        load();
    }

    public PlayerTribeData getPlayer(UUID uuid) { return cache.get(uuid); }

    public void setRank(UUID uuid, String tribe, String rank) {
        var data = new PlayerTribeData();
        data.tribeId = tribe;
        data.rankId = rank;
        cache.put(uuid, data);
        save();
    }

    private void save() {
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) { gson.toJson(cache, w); }
        } catch (IOException e) { e.printStackTrace(); }
    }

    private void load() {
        if (!Files.exists(file)) return;
        try (Reader r = Files.newBufferedReader(file)) {
            Map<UUID, PlayerTribeData> data = gson.fromJson(r, new TypeToken<Map<UUID, PlayerTribeData>>(){}.getType());
            if (data != null) cache.putAll(data);
        } catch (IOException e) { e.printStackTrace(); }
    }
}
