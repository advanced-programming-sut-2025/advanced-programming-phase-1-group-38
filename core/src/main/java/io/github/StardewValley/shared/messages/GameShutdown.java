// GameShutdown.java  (اعلام بستن بازی برای همه)
package io.github.StardewValley.shared.messages;
public class GameShutdown extends Message {
    public String gameId;
    public String reason;
    public GameShutdown(){}
    public GameShutdown(String gameId, String reason){ this.gameId=gameId; this.reason=reason; }
}