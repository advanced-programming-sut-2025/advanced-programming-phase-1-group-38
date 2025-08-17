package io.github.StardewValley.shared.dto;

import java.io.Serializable;

public class LobbyInfo implements Serializable {
    public String id;
    public String name;
    public boolean visible;
    public boolean isPrivate;
    public int capacity;
    public int memberCount;
    public String adminUsername;

    public LobbyInfo() {}
    public LobbyInfo(String id, String name, boolean visible, boolean isPrivate,
                     int capacity, int memberCount, String adminUsername) {
        this.id = id;
        this.name = name;
        this.visible = visible;
        this.isPrivate = isPrivate;
        this.capacity = capacity;
        this.memberCount = memberCount;
        this.adminUsername = adminUsername;
    }
}