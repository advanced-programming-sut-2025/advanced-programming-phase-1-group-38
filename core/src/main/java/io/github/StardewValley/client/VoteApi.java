package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

public class VoteApi {
    private final GameClient net = GameClient.getInstance();

    public void startKick(int targetUserId){
        VoteStartRequest r = new VoteStartRequest();
        r.token = ClientMessageHandler.token;
        r.type = VoteType.KICK;
        r.targetUserId = targetUserId;
        net.send(r);
    }

    public void startTerminate(){
        VoteStartRequest r = new VoteStartRequest();
        r.token = ClientMessageHandler.token;
        r.type = VoteType.TERMINATE;
        net.send(r);
    }

    public void voteYes(String voteId){
        VoteCast v = new VoteCast();
        v.token = ClientMessageHandler.token;
        v.voteId = voteId;
        v.yes = true;
        net.send(v);
    }

    public void voteNo(String voteId){
        VoteCast v = new VoteCast();
        v.token = ClientMessageHandler.token;
        v.voteId = voteId;
        v.yes = false;
        net.send(v);
    }
}