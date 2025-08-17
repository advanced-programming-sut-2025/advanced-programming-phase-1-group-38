// io/github/StardewValley/shared/dto/SavedGameInfo.java
package io.github.StardewValley.shared.dto;
public class SavedGameInfo {
    public String gameId;
    public String title;
    public long savedAtEpochMs;
    public int playersCount;
    public SavedGameInfo(){}
    public SavedGameInfo(String gameId, String title, long savedAtEpochMs, int playersCount){
        this.gameId=gameId; this.title=title; this.savedAtEpochMs=savedAtEpochMs; this.playersCount=playersCount;
    }
}