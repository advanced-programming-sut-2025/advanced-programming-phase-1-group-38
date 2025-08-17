// io/github/StardewValley/client/QuickNetTest.java
package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

import static io.github.StardewValley.shared.Net.HOST;

public class QuickNetTest {
    public static void main(String[] args) throws Exception {
        var client = GameClient.getInstance();
        client.connect(HOST);

        // 1) Login as Alice
        client.send(new LoginRequest("alice"));
        for (int i = 0; i < 50 && ClientMessageHandler.token == null; i++) Thread.sleep(100);
        if (ClientMessageHandler.token == null) {
            System.out.println("[Alice] login failed/no token");
            return;
        }
        System.out.println("[Alice] token = " + ClientMessageHandler.token);

        // 2) Create a lobby
        LobbyCreateRequest cr = new LobbyCreateRequest();
        cr.token = ClientMessageHandler.token;
        cr.name = "Test Lobby";
        cr.visible = true;
        cr.isPrivate = false;
        cr.capacity = 4;
        client.send(cr);

        // 3) Wait for lobby create ack
        for (int i = 0; i < 50 && ClientMessageHandler.lastCreatedLobbyId == null; i++) Thread.sleep(100);
        String myLobbyId = ClientMessageHandler.lastCreatedLobbyId;
        if (myLobbyId == null) {
            System.out.println("[Alice] lobby create ack not received");
            return;
        }

        // 4) Poll lobby list until players >= 2 (max 60s)
        boolean twoPlayers = false;
        for (int i = 0; i < 600; i++) { // 600 * 100ms = 60s
            client.send(new LobbyListRequest());
            Thread.sleep(100);
            Integer players = ClientMessageHandler.lastLobbyPlayers.get(myLobbyId);
            if (players != null && players >= 2) { twoPlayers = true; break; }
        }
        System.out.println("[Alice] players>=2 ? " + twoPlayers);
        if (!twoPlayers) {
            System.out.println("[Alice] no second player joined in time -> keep alive only");
            while (true) { Thread.sleep(1000); client.send(new Heartbeat(ClientMessageHandler.token)); }
        }

        // 5) Start game (owner only)
        GameStartRequest gs = new GameStartRequest();
        gs.token = ClientMessageHandler.token;
        gs.lobbyId = myLobbyId;
        client.send(gs);

        // 6) Wait for GameStarted and capture gameId
        for (int i = 0; i < 100 && ClientMessageHandler.lastGameId == null; i++) Thread.sleep(100);
        String gameId = ClientMessageHandler.lastGameId;
        if (gameId == null) {
            System.out.println("[Alice] GameStarted not received");
            while (true) { Thread.sleep(1000); client.send(new Heartbeat(ClientMessageHandler.token)); }
        }
        System.out.println("[Alice] Game started: " + gameId);

        // 7) Send a few presence samples (so Bob sees movement)
        for (int i = 0; i < 5; i++) {
            float x = 5 + i;
            float y = 3 + i * 0.5f;
            byte dir = (byte) (i % 4);
            boolean moving = true;
            client.send(new GamePresence(ClientMessageHandler.token, gameId, ClientMessageHandler.userId, x, y, dir, moving));
            Thread.sleep(200);
        }

        // 8) Start a TERMINATE vote during the game and vote YES as Alice
        new VoteApi().startTerminate();
        System.out.println("[Alice] started vote to TERMINATE");

        for (int i = 0; i < 200 && ClientMessageHandler.activeVoteId == null; i++) Thread.sleep(100);
        if (ClientMessageHandler.activeVoteId != null) {
            new VoteApi().voteYes(ClientMessageHandler.activeVoteId);
            System.out.println("[Alice] voted YES for voteId=" + ClientMessageHandler.activeVoteId);
        } else {
            System.out.println("[Alice] no active vote detected");
        }

        // 9) Keep the connection alive
        while (true) {
            Thread.sleep(1000);
            client.send(new Heartbeat(ClientMessageHandler.token));
        }
    }
}