package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

import static io.github.StardewValley.shared.Net.HOST;

public class QuickSaveLoadBob {
    public static void main(String[] args) throws Exception {
        var client = GameClient.getInstance();
        client.connect(HOST);

        // 1) Login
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
            jr.password = null;
            client.send(jr);
            System.out.println("[Bob] requested join -> " + jr.lobbyId);
        } else {
            System.out.println("[Bob] no lobby to join");
        }

        // 4) Keep alive and observe: GameStarted, Presence, GameShutdown (after save), then GameStarted again after Load
        while (true) {
            Thread.sleep(1000);
            client.send(new Heartbeat(ClientMessageHandler.token));
        }
    }
}