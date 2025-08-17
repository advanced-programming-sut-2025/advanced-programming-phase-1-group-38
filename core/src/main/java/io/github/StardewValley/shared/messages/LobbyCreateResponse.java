package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LobbyCreateResponse extends Message implements Serializable {
    public boolean ok;
    public String lobbyId;
    public String reason;
}