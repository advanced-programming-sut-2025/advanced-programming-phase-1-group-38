package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class VoteResult extends Message implements Serializable {
    public String voteId;
    public VoteType type;
    public boolean passed;
    public String reason;
    public Integer targetUserId; // برای KICK

    public VoteResult() {}
}