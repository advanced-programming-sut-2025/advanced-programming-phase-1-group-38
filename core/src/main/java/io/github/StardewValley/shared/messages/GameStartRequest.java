// GameStartRequest.java
package io.github.StardewValley.shared.messages;
public class GameStartRequest extends Message {
    public String token;
    public String lobbyId;
    public GameStartRequest() {}
    public GameStartRequest(String token, String lobbyId){ this.token=token; this.lobbyId=lobbyId; }
}