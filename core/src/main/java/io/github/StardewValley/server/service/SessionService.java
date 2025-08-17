package io.github.StardewValley.server.service;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionService {
    private static final long TTL_MS = 2 * 60 * 1000;
    private final Map<String,Integer> tokenToUser = new ConcurrentHashMap<>();
    private final Map<String,Long> expiry = new ConcurrentHashMap<>();
    // فیلد جدید
    private final Map<Integer, String> names = new ConcurrentHashMap<>();

    public void setName(int uid, String name){ names.put(uid, name); }
    public String nameOf(int uid){ return names.getOrDefault(uid, "user-"+uid); }

    public String issue(int userId){
        String t = UUID.randomUUID().toString();
        tokenToUser.put(t, userId);

        expiry.put(t, System.currentTimeMillis()+TTL_MS);
        return t;
    }
    public boolean validate(String t){
        Long e = expiry.get(t);
        return e != null && e > System.currentTimeMillis();
    }
    public void touch(String t){ if (expiry.containsKey(t)) expiry.put(t, System.currentTimeMillis()+TTL_MS); }
    public int userOf(String t){ return tokenToUser.getOrDefault(t, -1); }
}