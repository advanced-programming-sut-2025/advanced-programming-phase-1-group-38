package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class VoteStartRequest extends Message implements Serializable {
    public VoteType type;
    public Integer targetUserId; // فقط برای KICK
    public VoteStartRequest() {}
}