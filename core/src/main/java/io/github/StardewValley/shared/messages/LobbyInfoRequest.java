// io/github/StardewValley/shared/messages/LobbyInfoRequest.java
package io.github.StardewValley.shared.messages;

public class LobbyInfoRequest extends Message {
    public String lobbyId; // اگر null باشد، لابی فعلی کاربر لحاظ می‌شود
    public LobbyInfoRequest() {}
    public LobbyInfoRequest(String token, String lobbyId){ this.token = token; this.lobbyId = lobbyId; }
}