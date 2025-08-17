package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class Heartbeat extends Message implements Serializable {
    public Heartbeat() {}
    public Heartbeat(String token){ this.token = token; }
}