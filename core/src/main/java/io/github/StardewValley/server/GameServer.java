package io.github.StardewValley.server;

import com.esotericsoftware.kryonet.Server;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import io.github.StardewValley.server.service.GameService;
import io.github.StardewValley.server.service.LobbyService;
import io.github.StardewValley.server.service.SessionService;
import io.github.StardewValley.server.service.VoteService;
import io.github.StardewValley.shared.KryoRegistry;
import io.github.StardewValley.shared.messages.LobbyListResponse;
import io.github.StardewValley.shared.messages.Message;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static io.github.StardewValley.shared.Net.*;

public class GameServer {

    private final Server server = new Server(KryoRegistry.BUFFER_LIMIT, KryoRegistry.BUFFER_LIMIT);
    private final Map<Integer, ClientConnection> clients = new ConcurrentHashMap<>();

    private final SessionService sessions = new SessionService();
    private final LobbyService lobbies = new LobbyService();
    private final VoteService votes = new VoteService();
    private final GameService games = new GameService();                       // <-- اضافه شد

    private final ServerMessageHandler handler =
            new ServerMessageHandler(clients, sessions, lobbies, votes, this, games); // <-- پاس دادن

    public GameServer() throws IOException {

        server.start();
        KryoRegistry.registerClasses(server.getKryo());
        // ✅ درست: TCP و UDP جدا با کاما
        server.bind(TCP_PORT, UDP_PORT);

        server.addListener(new Listener() {
            @Override public void connected(Connection c) {
                clients.put(c.getID(), new ClientConnection(c));
            }
            @Override public void disconnected(Connection c) {
                ClientConnection cc = clients.remove(c.getID());
                if (cc != null && cc.getUserId() != -1) {
                    lobbies.leave(cc.getUserId());
                    broadcastLobbyList(); // خروج یک نفر → بروزرسانی لیست
                }
            }
            @Override public void received(Connection c, Object obj) {
                handler.handle(c, obj);
                votes.pollTimeouts(); // برای timeout رأی‌ها
            }
        });
    }

    /** ارسال پیام به مجموعه‌ای از شناسه‌ٔ کاربران */
    public void broadcastToUsers(Iterable<Integer> userIds, Message msg) {
        for (Integer uid : userIds) {
            clients.values().stream()
                    .filter(c -> c.getUserId() == uid)
                    .findFirst()
                    .ifPresent(c -> c.send(msg));
        }
    }

    public void broadcastLobbyList() {
        LobbyListResponse resp = new LobbyListResponse();
        resp.lobbies = lobbies.summaries();
        for (ClientConnection cc : clients.values()) cc.send(resp);
    }

    public void stop() {
        try { server.stop(); } catch (Exception ignored) {}
    }

    public static void main(String[] args) throws Exception {
        GameServer gs = new GameServer();
        Runtime.getRuntime().addShutdownHook(new Thread(gs::stop));
        System.out.println("[Server] started on " + TCP_PORT + "/" + UDP_PORT);
    }
}