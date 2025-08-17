// GamePresence.java
package io.github.StardewValley.shared.messages;
public class GamePresence extends Message {
    public String token;
    public String gameId;
    public int userId;
    public float x, y;
    public byte direction;
    public boolean moving;
    public GamePresence() {}
    public GamePresence(String token, String gameId, int userId, float x, float y, byte direction, boolean moving){
        this.token=token; this.gameId=gameId; this.userId=userId; this.x=x; this.y=y; this.direction=direction; this.moving=moving;
    }
}