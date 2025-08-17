// GameTimeSync.java
package io.github.StardewValley.shared.messages;
public class GameTimeSync extends Message {
    public String gameId;
    public int minute;    // 0..59
    public int hour;      // 0..23
    public int day;       // از 1 شروع کن یا هرچی ساده‌ست
    public long totalMinutes;
    public GameTimeSync(){}
    public GameTimeSync(String gameId, int minute, int hour, int day, long totalMinutes){
        this.gameId=gameId; this.minute=minute; this.hour=hour; this.day=day; this.totalMinutes=totalMinutes;
    }
}