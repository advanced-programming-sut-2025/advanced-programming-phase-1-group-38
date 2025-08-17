package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LobbyCreateRequest extends Message implements Serializable {
    public String name;
    public boolean visible;
    public boolean isPrivate;
    public int capacity = 4;
    public String password; // nullable
    public LobbyCreateRequest() {}
}