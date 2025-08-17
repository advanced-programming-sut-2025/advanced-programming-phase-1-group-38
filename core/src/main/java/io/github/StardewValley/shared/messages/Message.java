package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class Message implements Serializable {
    public String type;
    public String reqId;
    public String token;
}