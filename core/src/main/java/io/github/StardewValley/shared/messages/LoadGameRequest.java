// LoadGameRequest.java
package io.github.StardewValley.shared.messages;
public class LoadGameRequest extends Message {
    public String token;
    public String gameId; // همون شناسه فایل ذخیره
    public LoadGameRequest(){}
    public LoadGameRequest(String token, String gameId){ this.token=token; this.gameId=gameId; }
}