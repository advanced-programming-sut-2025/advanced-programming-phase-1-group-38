package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class VoteStatus extends Message implements Serializable {
    public String voteId;
    public VoteType type;
    public int initiatorId;
    public Integer targetUserId; // nullable
    public int yesCount;
    public int noCount;
    public int total;
    public long remainingMs;

    public VoteStatus() {}
}