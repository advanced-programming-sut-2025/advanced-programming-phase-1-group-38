// io/github/StardewValley/server/service/LobbyService.java
package io.github.StardewValley.server.service;

import io.github.StardewValley.shared.dto.LobbySummary;

import java.util.*;
import java.util.concurrent.*;

public class LobbyService {

    public static class Lobby {
        public final String id;
        public final String name;

        public volatile boolean visible;     // قابل تغییر
        public final boolean isPrivate;
        public final int capacity;
        public final String password;        // nullable

        // ادمین باید قابل انتقال باشد => final نباشد
        public volatile int ownerId;

        // اعضا
        private final Set<Integer> members = ConcurrentHashMap.newKeySet();

        // متادیتا برای پاکسازی خودکار
        public final long createdAt = System.currentTimeMillis();
        public volatile long lastJoinAt = createdAt;

        Lobby(String id, String name, boolean visible, boolean isPrivate,
              int capacity, String password, int ownerId) {
            this.id = id;
            this.name = name;
            this.visible = visible;
            this.isPrivate = isPrivate;
            this.capacity = capacity;
            this.password = password;
            this.ownerId = ownerId;
        }

        public Set<Integer> members() { return members; }
        public boolean isMember(int uid) { return members.contains(uid); }
    }

    // همه لابی‌ها و نگاشت کاربر→لابی
    private final Map<String, Lobby> lobbies = new ConcurrentHashMap<>();
    private final Map<Integer, String> userLobby = new ConcurrentHashMap<>();

    // زمان‌بند برای پاکسازی ۵ دقیقه‌ای
    private final ScheduledExecutorService scheduler = Executors.newSingleThreadScheduledExecutor();

    public LobbyService() {
        // هر 60 ثانیه لابی‌های تنها (فقط owner) که 5 دقیقه کسی join نکرده را حذف کن
        scheduler.scheduleAtFixedRate(this::pruneStale, 60, 60, TimeUnit.SECONDS);
    }

    /** ساخت لابی جدید و عضو کردن سازنده (ownerId) */
    public Lobby create(String name, boolean visible, boolean isPrivate, int capacity, String password, int ownerId) {
        String id = UUID.randomUUID().toString().substring(0, 8);
        String nm = (name == null || name.isBlank()) ? ("Lobby-" + id) : name;
        int cap = Math.max(1, Math.min(capacity, 4));

        Lobby l = new Lobby(id, nm, visible, isPrivate, cap, password, ownerId);
        lobbies.put(id, l);

        // مالک را عضو کن
        l.members().add(ownerId);
        userLobby.put(ownerId, id);
        l.lastJoinAt = System.currentTimeMillis();
        return l;
    }

    /** پیوستن به لابی (با بررسی ظرفیت/پسورد) */
    public boolean join(int userId, String lobbyId, String password) {
        Lobby l = lobbies.get(lobbyId);
        if (l == null) return false;
        if (l.isPrivate && (l.password == null || !l.password.equals(password))) return false;
        if (l.members().size() >= l.capacity) return false;

        // اگر قبلاً در لابی دیگری است، جدا شود
        leave(userId);

        l.members().add(userId);
        userLobby.put(userId, lobbyId);
        l.lastJoinAt = System.currentTimeMillis();
        return true;
    }

    /** تغییر visibility (برای دکمه‌های مدیریتی احتمالی یا رأی terminate در لابی) */
    public void setVisible(String lobbyId, boolean v){
        Lobby l = lobbies.get(lobbyId);
        if (l != null) l.visible = v;
    }

    /** ترک لابی: اگر owner رفت و کسی ماند، مالک جدید تعیین می‌شود؛ اگر کسی نماند، لابی حذف می‌شود. */
    public void leave(int userId) {
        String lid = userLobby.remove(userId);
        if (lid == null) return;

        Lobby l = lobbies.get(lid);
        if (l == null) return;

        l.members().remove(userId);

        if (l.members().isEmpty()) { // هیچ‌کس نماند
            close(l.id);
            return;
        }

        // اگر ادمین رفت ولی اعضا باقی ماندند → انتقال مالکیت به یکی از اعضای باقی‌مانده
        if (userId == l.ownerId) {
            int newOwner = l.members().iterator().next(); // هر عضو باقی‌مانده
            l.ownerId = newOwner;
        }
    }

    /** بستن لابی (حذف و پاکسازی map کاربر→لابی) */
    public void close(String lobbyId) {
        Lobby l = lobbies.remove(lobbyId);
        if (l == null) return;
        for (Integer uid : l.members()) {
            userLobby.remove(uid);
        }
        l.members().clear();
    }

    /** اخراج یک کاربر از لابی؛ اگر owner اخراج شد، مالکیت منتقل شود. اگر خالی شد، حذف. */
    public void kick(String lobbyId, int userId) {
        Lobby l = lobbies.get(lobbyId);
        if (l == null) return;

        l.members().remove(userId);
        userLobby.remove(userId);

        if (l.members().isEmpty()) {
            close(l.id);
            return;
        }

        if (userId == l.ownerId) {
            int newOwner = l.members().iterator().next();
            l.ownerId = newOwner;
        }
    }

    /** لابی فعلی کاربر */
    public Lobby lobbyOfUser(int userId) {
        String lid = userLobby.get(userId);
        return lid == null ? null : lobbies.get(lid);
    }

    public Collection<Lobby> all() { return lobbies.values(); }

    /** پاکسازی لابی‌هایی که ۵ دقیقه تنها مانده‌اند (فقط owner عضو بوده و کسی جوین نکرده) */
    private void pruneStale() {
        long now = System.currentTimeMillis();
        for (Lobby l : new ArrayList<>(lobbies.values())) {
            if (l.members().size() == 1 && l.isMember(l.ownerId)) {
                if (now - l.lastJoinAt > 5 * 60_000L) {
                    close(l.id);
                }
            }
        }
    }

    /** خروجی برای لیست لابی‌ها (فقط visible) + اضافه کردن createdAt برای فیلتر recent */
    public ArrayList<LobbySummary> summaries(){
        ArrayList<LobbySummary> list = new ArrayList<>();
        for (Lobby l : lobbies.values()) {
            if (l.visible) {
                list.add(new LobbySummary(
                        l.id, l.name, l.visible, l.isPrivate, l.capacity, l.members().size(), l.createdAt
                ));
            }
        }
        return list;
    }
}