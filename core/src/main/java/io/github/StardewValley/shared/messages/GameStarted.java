// GameStarted.java  (اعلام برای همه‌ی بازیکنان حاضر)
package io.github.StardewValley.shared.messages;
import java.util.List;
public class GameStarted extends Message {
    public String gameId;
    public List<Integer> playerIds;
    public GameStarted() {}
    public GameStarted(String gameId, List<Integer> playerIds){ this.gameId=gameId; this.playerIds=playerIds; }
}