package io.github.StardewValley.shared;

import com.esotericsoftware.kryo.Kryo;
import io.github.StardewValley.shared.dto.LobbySummary;
import io.github.StardewValley.shared.dto.SavedGameInfo;
import io.github.StardewValley.shared.dto.SavedGameItem;
import io.github.StardewValley.shared.messages.*;
import java.util.ArrayList;
import java.util.HashMap;

public final class KryoRegistry {
    public static final int BUFFER_LIMIT = 1024 * 512;
    private KryoRegistry(){}

    public static void registerClasses(Kryo kryo) {
        // پایه
        kryo.register(Message.class);

        // Auth / Session
        kryo.register(LoginRequest.class);
        kryo.register(LoginResponse.class);
        kryo.register(Heartbeat.class);

        // Lobby
        kryo.register(LobbyListRequest.class);
        kryo.register(LobbyListResponse.class);
        kryo.register(LobbySummary.class);
        kryo.register(LobbyCreateRequest.class);
        kryo.register(LobbyCreateResponse.class);
        kryo.register(LobbyJoinRequest.class);
        kryo.register(LobbyJoinResponse.class);
        kryo.register(LobbyLeaveRequest.class);
        kryo.register(LobbyLeaveResponse.class);

        kryo.register(LobbyInfoRequest.class);
        kryo.register(LobbyInfoResponse.class);
        kryo.register(LobbyInfoResponse.Member.class);

        kryo.register(GameStartRequest.class);
        kryo.register(GameStartResponse.class);
        kryo.register(GameStarted.class);
        kryo.register(GamePresence.class);
        kryo.register(GameShutdown.class);

        kryo.register(SaveAndLeaveRequest.class);
        kryo.register(SaveAndLeaveResponse.class);
        kryo.register(SavedGamesRequest.class);
        kryo.register(SavedGamesResponse.class);
        kryo.register(SavedGameInfo.class);
        kryo.register(LoadGameRequest.class);
        kryo.register(LoadGameResponse.class);

        kryo.register(java.util.ArrayList.class);
        kryo.register(java.util.HashMap.class);
        kryo.register(PlayerRemovedFromGame.class);
        kryo.register(SavedGameItem.class);

        // داخل registerClasses(...)
        kryo.register(VoteType.class);
        kryo.register(VoteStartRequest.class);
        kryo.register(VoteCast.class);
        kryo.register(VoteStatus.class);
        kryo.register(VoteResult.class);

        kryo.register(ArrayList.class);
        kryo.register(HashMap.class);
        kryo.register(String[].class);
    }
}