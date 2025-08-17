// LoadGameResponse.java
package io.github.StardewValley.shared.messages;
import java.util.List;
public class LoadGameResponse extends Message {
    public boolean ok;
    public String reason;
    public String gameId;
    public List<Integer> playerIds; // بازیکنان بازی لود شده
}