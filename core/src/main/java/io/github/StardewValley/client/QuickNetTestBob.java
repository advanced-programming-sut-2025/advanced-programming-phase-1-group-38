// io/github/StardewValley/client/QuickNetTestBob.java
package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

import static io.github.StardewValley.shared.Net.HOST;

public class QuickNetTestBob {
    public static void main(String[] args) throws Exception {
        var client = GameClient.getInstance();
        client.connect(HOST);

        // 1) Login as Bob
        client.send(new LoginRequest("bob"));
        for (int i = 0; i < 50 && ClientMessageHandler.token == null; i++) Thread.sleep(100);
        if (ClientMessageHandler.token == null) { System.out.println("[Bob] login failed"); return; }

        // 2) Ask lobby list
        client.send(new LobbyListRequest());
        Thread.sleep(400);

        // 3) Join first visible lobby
        if (ClientMessageHandler.lastLobbyIdFromList != null) {
            LobbyJoinRequest jr = new LobbyJoinRequest();
            jr.token = ClientMessageHandler.token;
            jr.lobbyId = ClientMessageHandler.lastLobbyIdFromList;
            jr.password = null; // not private
            client.send(jr);
            System.out.println("[Bob] requested join -> " + jr.lobbyId);
        } else {
            System.out.println("[Bob] no lobby to join");
        }

        // (اختیاری) کمی صبر تا GameStarted بیاد/بازی شروع بشه
        for (int i = 0; i < 100 && ClientMessageHandler.lastGameId == null; i++) Thread.sleep(100);

        // 4) When a vote appears, vote YES as Bob
        for (int i = 0; i < 200 && ClientMessageHandler.activeVoteId == null; i++) Thread.sleep(100);
        if (ClientMessageHandler.activeVoteId != null) {
            new VoteApi().voteYes(ClientMessageHandler.activeVoteId);
            System.out.println("[Bob] voted YES for voteId=" + ClientMessageHandler.activeVoteId);
        } else {
            System.out.println("[Bob] no active vote to cast");
        }

        // 5) Keep alive
        while (true) {
            Thread.sleep(1000);
            client.send(new Heartbeat(ClientMessageHandler.token));
        }
    }
}