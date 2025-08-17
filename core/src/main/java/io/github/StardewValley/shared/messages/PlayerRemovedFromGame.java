// io/github/StardewValley/shared/messages/PlayerRemovedFromGame.java
package io.github.StardewValley.shared.messages;

public class PlayerRemovedFromGame extends Message {
    public String gameId;
    public int userId;
    public String reason;

    public PlayerRemovedFromGame() {}
    public PlayerRemovedFromGame(String gameId, int userId, String reason) {
        this.gameId = gameId;
        this.userId = userId;
        this.reason = reason;
    }
}