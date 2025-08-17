package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class VoteCast extends Message implements Serializable {
    public String voteId;
    public boolean yes;
    public VoteCast() {}
}