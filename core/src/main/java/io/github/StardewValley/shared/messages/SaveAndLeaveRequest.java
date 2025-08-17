// SaveAndLeaveRequest.java
package io.github.StardewValley.shared.messages;

public class SaveAndLeaveRequest extends Message {
    public String token;
    public String gameId;
    public String title; // <— همینی که لازم داری
    public SaveAndLeaveRequest() {}
    public SaveAndLeaveRequest(String token, String gameId, String title){
        this.token = token; this.gameId = gameId; this.title = title;
    }
}