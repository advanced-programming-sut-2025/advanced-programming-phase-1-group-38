// io/github/StardewValley/server/service/GameService.java
package io.github.StardewValley.server.service;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import io.github.StardewValley.shared.dto.SavedGameInfo;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public class GameService {

    /** یک سشن ساده‌ی بازی با تایمر زمان داخل بازی */
    public static class GameWrapper {
        public final String id;
        public final Set<Integer> players = ConcurrentHashMap.newKeySet();
        public volatile boolean active = true;

        // زمان داخل بازی (ساده)
        public int minute = 0, hour = 6, day = 1;
        public long totalMinutes = 0;

        private Timer timer;

        public GameWrapper(String id, Collection<Integer> players){
            this.id = id;
            if (players != null) this.players.addAll(players);

            // هر 1 ثانیه = 1 دقیقه‌ی بازی
            timer = new Timer("GameTime-" + id, true);
            timer.scheduleAtFixedRate(new TimerTask() {
                @Override public void run() {
                    if (!active) return;
                    minute++;
                    totalMinutes++;
                    if (minute >= 60) {
                        minute = 0; hour++;
                        if (hour >= 24) { hour = 0; day++; }
                    }
                }
            }, 1000, 1000);
        }

        public void stop(){
            active = false;
            if (timer != null) timer.cancel();
        }
    }

    private final Map<String, GameWrapper> games = new ConcurrentHashMap<>();
    private final Gson gson = new Gson();
    private final File saveDir = new File("saves/games");

    public GameService() {
        saveDir.mkdirs();
    }

    /** ساخت سشن جدید */
    public GameWrapper createGame(Collection<Integer> players){
        String id = UUID.randomUUID().toString().substring(0, 8);
        GameWrapper g = new GameWrapper(id, players);
        games.put(id, g);
        return g;
    }

    /** گرفتن سشن با id */
    public GameWrapper get(String id){ return games.get(id); }

    /** پایان/حذف سشن */
    public void terminate(String id){
        GameWrapper g = games.remove(id);
        if (g != null) g.stop();
    }

    // ---------- متدهای لازم برای Voting وسط بازی ----------

    /** پیدا کردن سشنی که این کاربر داخلش است (اگر نبود null) */
    public GameWrapper userGame(int userId){
        for (GameWrapper g : games.values()){
            if (g.players.contains(userId)) return g;
        }
        return null;
    }

    /** اخراج بازیکن از سشن؛ اگر خالی شد، سشن را ببند */
    public boolean removePlayer(String gameId, int userId){
        GameWrapper g = games.get(gameId);
        if (g == null) return false;
        boolean removed = g.players.remove(userId);
        if (removed && g.players.isEmpty()){
            terminate(gameId);
        }
        return removed;
    }

    /** گرفتن مجموعه‌ی بازیکنان یک سشن */
    public Set<Integer> playersOf(String gameId){
        GameWrapper g = games.get(gameId);
        return (g == null) ? Collections.emptySet() : new LinkedHashSet<>(g.players);
    }

    // ---------- ذخیره/لود ساده روی دیسک (JSON) ----------

    /** ذخیره‌ی وضعیت بازی به JSON */
    public boolean save(String gameId, String title){
        try {
            GameWrapper g = games.get(gameId);
            if (g == null) return false;

            Map<String, Object> dump = new HashMap<>();
            dump.put("id", g.id);
            dump.put("players", new ArrayList<>(g.players));
            dump.put("minute", g.minute);
            dump.put("hour", g.hour);
            dump.put("day", g.day);
            dump.put("totalMinutes", g.totalMinutes);
            dump.put("title", title);
            dump.put("savedAt", System.currentTimeMillis());

            File f = new File(saveDir, gameId + ".json");
            try (FileWriter w = new FileWriter(f)) {
                gson.toJson(dump, w);
            }
            return true;
        } catch (Exception e){
            e.printStackTrace();
            return false;
        }
    }

    /** لود بازی از JSON و اگر run نبود دوباره راه‌اندازی کن */
    public io.github.StardewValley.shared.messages.LoadGameResponse load(String gameId){
        try{
            File f = new File(saveDir, gameId + ".json");
            if (!f.exists()){
                var r = new io.github.StardewValley.shared.messages.LoadGameResponse();
                r.ok = false; r.reason = "not found";
                return r;
            }

            Map<String, Object> data;
            try (FileReader r = new FileReader(f)) {
                Type t = new TypeToken<Map<String, Object>>(){}.getType();
                data = gson.fromJson(r, t);
            }

            @SuppressWarnings("unchecked")
            List<Double> playersD = (List<Double>) data.get("players");
            List<Integer> players = new ArrayList<>();
            for (Double d : playersD) players.add(d.intValue());

            GameWrapper existing = games.get(gameId);
            GameWrapper g = (existing != null) ? existing : new GameWrapper(gameId, players);
            g.minute       = ((Double) data.get("minute")).intValue();
            g.hour         = ((Double) data.get("hour")).intValue();
            g.day          = ((Double) data.get("day")).intValue();
            g.totalMinutes = ((Double) data.get("totalMinutes")).longValue();
            games.put(gameId, g);

            var resp = new io.github.StardewValley.shared.messages.LoadGameResponse();
            resp.ok = true; resp.gameId = gameId; resp.playerIds = players;
            return resp;
        } catch (Exception e){
            e.printStackTrace();
            var resp = new io.github.StardewValley.shared.messages.LoadGameResponse();
            resp.ok = false; resp.reason = e.getMessage();
            return resp;
        }
    }

    /** لیست سیوها برای نمایش */
    public List<SavedGameInfo> listSaves(){
        List<SavedGameInfo> items = new ArrayList<>();
        File[] files = saveDir.listFiles((dir, name) -> name.endsWith(".json"));
        if (files == null) return items;

        for (File f : files){
            try{
                String s = Files.readString(f.toPath());
                Map<String, Object> data = gson.fromJson(s, Map.class);
                String id = (String) data.get("id");
                String title = (String) data.get("title");
                Double savedAt = (Double) data.get("savedAt");
                List<?> players = (List<?>) data.get("players");
                items.add(new SavedGameInfo(id, title, savedAt.longValue(), players.size()));
            } catch (Exception ignore){}
        }
        return items;
    }
}