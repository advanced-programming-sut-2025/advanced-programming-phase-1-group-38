package io.github.StardewValley.shared.dto;

import java.io.Serializable;

public class LobbySummary implements Serializable {
    public String id;
    public String name;
    public boolean visible;
    public boolean isPrivate;
    public int capacity;
    public int players;
    public long createdAtEpochMs;   // ⬅️ اضافه شد


    public LobbySummary() {}
    public LobbySummary(String id, String name, boolean visible, boolean isPrivate, int capacity, int players,long createdAtEpochMs) {
        this.id = id; this.name = name; this.visible = visible; this.isPrivate = isPrivate;
        this.capacity = capacity; this.players = players; this.createdAtEpochMs = createdAtEpochMs;
    }
}