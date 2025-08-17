package io.github.StardewValley.client;

import com.esotericsoftware.kryonet.Client;
import com.esotericsoftware.kryonet.Connection;
import com.esotericsoftware.kryonet.Listener;
import io.github.StardewValley.shared.KryoRegistry;
import io.github.StardewValley.shared.messages.Message;

import static io.github.StardewValley.shared.Net.TCP_PORT;
import static io.github.StardewValley.shared.Net.UDP_PORT;

public class GameClient {
    private static GameClient instance;
    private final Client client = new Client(KryoRegistry.BUFFER_LIMIT, KryoRegistry.BUFFER_LIMIT);
    private volatile boolean connected = false;

    private GameClient() {
        KryoRegistry.registerClasses(client.getKryo());
        client.start();
        client.addListener(new Listener() {
            public void connected(Connection c) { connected = true; System.out.println("[Client] connected"); }
            public void disconnected(Connection c) { connected = false; System.out.println("[Client] disconnected"); }
            public void received(Connection c, Object obj) {
                if (obj instanceof Message m) ClientMessageHandler.handle(m);
            }
        });
    }
    public static synchronized GameClient getInstance() {
        if (instance == null) instance = new GameClient();
        return instance;
    }
    // داخل کلاس GameClient
    public boolean isConnected() {
        return client != null && client.isConnected();
    }

    public void connect(String host) throws Exception {
        client.start();
        KryoRegistry.registerClasses(client.getKryo());
        client.connect(5000, host, TCP_PORT, UDP_PORT);   // ✅ همین پورت‌ها
    }
    public void send(Message m){ client.sendTCP(m); }
}