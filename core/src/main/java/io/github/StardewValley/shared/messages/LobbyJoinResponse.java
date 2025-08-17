package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LobbyJoinResponse extends Message implements Serializable {
    public boolean ok;
    public String lobbyId;
    public String lobbyName;
    public String reason;
}