// io/github/StardewValley/shared/dto/SavedGameItem.java
package io.github.StardewValley.shared.dto;

import java.util.ArrayList;
import java.util.Date;

public class SavedGameItem {
    public String gameId;                 // شناسه‌ی بازی سیو‌شده
    public long savedAtMillis;            // زمان سیو (epoch millis)
    public ArrayList<Integer> playerIds;  // شناسه‌ی بازیکن‌ها در آن سیو

    public SavedGameItem() { }

    public SavedGameItem(String gameId, long savedAtMillis, ArrayList<Integer> playerIds) {
        this.gameId = gameId;
        this.savedAtMillis = savedAtMillis;
        this.playerIds = playerIds;
    }

    @Override
    public String toString() {
        return "SavedGameItem{" +
                "gameId='" + gameId + '\'' +
                ", savedAt=" + new Date(savedAtMillis) +
                ", playerIds=" + playerIds +
                '}';
    }
}