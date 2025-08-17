package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

import static io.github.StardewValley.shared.Net.HOST;

public class QuickSaveLoadAlice {
    public static void main(String[] args) throws Exception {
        var client = GameClient.getInstance();
        client.connect(HOST);

        // 1) Login
        client.send(new LoginRequest("alice"));
        for (int i = 0; i < 50 && ClientMessageHandler.token == null; i++) Thread.sleep(100);
        if (ClientMessageHandler.token == null) { System.out.println("[Alice] login failed/no token"); return; }
        System.out.println("[Alice] token = " + ClientMessageHandler.token);

        // 2) Create lobby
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
        if (myLobbyId == null) { System.out.println("[Alice] lobby create ack not received"); return; }

        // 4) Poll lobby list until players >= 2 (up to 60s)
        boolean twoPlayers = false;
        for (int i = 0; i < 600; i++) {
            client.send(new LobbyListRequest());
            Thread.sleep(100);
            Integer players = ClientMessageHandler.lastLobbyPlayers.get(myLobbyId);
            if (players != null && players >= 2) { twoPlayers = true; break; }
        }
        System.out.println("[Alice] players>=2 ? " + twoPlayers);
        if (!twoPlayers) {
            System.out.println("[Alice] second player didn't join -> exit");
            return;
        }

        // 5) Start game (only owner)
        GameStartRequest gs = new GameStartRequest();
        gs.token = ClientMessageHandler.token;
        gs.lobbyId = myLobbyId;
        client.send(gs);

        // 6) Wait for GameStarted and get gameId
        for (int i = 0; i < 100 && ClientMessageHandler.lastGameId == null; i++) Thread.sleep(100);
        String gameId = ClientMessageHandler.lastGameId;
        if (gameId == null) {
            System.out.println("[Alice] GameStarted not received");
            return;
        }
        System.out.println("[Alice] Game started: " + gameId);

        // 7) Send some presence samples
        for (int i = 0; i < 5; i++) {
            float x = 5 + i;
            float y = 3 + i * 0.5f;
            byte dir = (byte) (i % 4);
            boolean moving = true;
            client.send(new GamePresence(ClientMessageHandler.token, gameId, ClientMessageHandler.userId, x, y, dir, moving));
            Thread.sleep(200);
        }

        // 8) Save & Leave
        SaveAndLeaveRequest save = new SaveAndLeaveRequest();
        save.token = ClientMessageHandler.token;
        save.gameId = gameId;
        save.title = "Auto save by Alice";
        client.send(save);
        System.out.println("[Alice] SaveAndLeave sent for gameId=" + gameId);

        // 9) Small wait to let shutdown broadcast arrive
        Thread.sleep(1000);

        // 10) (اختیاری) لیست سیوها
        client.send(new SavedGamesRequest(ClientMessageHandler.token));
        Thread.sleep(300);

        // 11) Load the same gameId
        LoadGameRequest load = new LoadGameRequest();
        load.token = ClientMessageHandler.token;
        load.gameId = gameId;
        client.send(load);
        System.out.println("[Alice] LoadGame sent for gameId=" + gameId);

        // 12) Keep alive and watch logs (GameStarted broadcast after load)
        while (true) {
            Thread.sleep(1000);
            client.send(new Heartbeat(ClientMessageHandler.token));
        }
    }
}