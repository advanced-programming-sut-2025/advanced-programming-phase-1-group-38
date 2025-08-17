package io.github.StardewValley.shared.messages;

import io.github.StardewValley.shared.dto.LobbySummary;
import java.io.Serializable;
import java.util.ArrayList;

public class LobbyListResponse extends Message implements Serializable {
    public ArrayList<LobbySummary> lobbies = new ArrayList<>();
}