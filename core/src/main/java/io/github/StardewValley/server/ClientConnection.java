package io.github.StardewValley.server;

import com.esotericsoftware.kryonet.Connection;
import io.github.StardewValley.shared.messages.Message;

public class ClientConnection {
    private final Connection connection;
    private int userId = -1;

    public ClientConnection(Connection c){ this.connection = c; }
    public void send(Message msg){ connection.sendTCP(msg); }
    public Connection getConnection(){ return connection; }

    public int getUserId(){ return userId; }
    public void setUserId(int id){ this.userId = id; }
}