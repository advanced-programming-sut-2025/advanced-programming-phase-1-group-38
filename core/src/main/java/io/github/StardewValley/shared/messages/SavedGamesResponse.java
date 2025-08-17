// SavedGamesResponse.java
package io.github.StardewValley.shared.messages;
import java.util.List;
import io.github.StardewValley.shared.dto.SavedGameInfo;
public class SavedGamesResponse extends Message {
    public List<SavedGameInfo> items;
}