package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LobbyJoinRequest extends Message implements Serializable {
    public String lobbyId;
    public String password; // nullable
    public LobbyJoinRequest() {}
}