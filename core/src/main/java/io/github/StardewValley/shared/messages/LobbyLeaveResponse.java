package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LobbyLeaveResponse extends Message implements Serializable {
    public boolean ok;
    public String reason;
}