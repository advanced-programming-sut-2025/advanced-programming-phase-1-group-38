// SavedGamesRequest.java
package io.github.StardewValley.shared.messages;
public class SavedGamesRequest extends Message {
    public String token;
    public SavedGamesRequest(){}
    public SavedGamesRequest(String token){ this.token=token; }
}