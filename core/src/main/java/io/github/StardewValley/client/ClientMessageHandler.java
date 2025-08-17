// io/github/StardewValley/client/ClientMessageHandler.java
package io.github.StardewValley.client;

import io.github.StardewValley.shared.messages.*;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ClientMessageHandler {

    // Auth
    public static volatile String token;
    public static volatile int userId;
    // ClientMessageHandler.java
    public static Runnable onLoginOk;
    public static java.util.function.Consumer<String> onLoginFail;

    // Lobby tracking for tests
    public static volatile String lastCreatedLobbyId;
    public static volatile String lastLobbyIdFromList;
    public static final Map<String, Integer> lastLobbyPlayers = new ConcurrentHashMap<>();
    public static final java.util.List<io.github.StardewValley.shared.dto.LobbySummary> lastLobbySnapshot =
            new java.util.concurrent.CopyOnWriteArrayList<>();
    public static final java.util.concurrent.atomic.AtomicBoolean lastLobbySnapshotDirty =
            new java.util.concurrent.atomic.AtomicBoolean(false);
    public static volatile LobbyInfoResponse lastLobbyInfo;

    // Voting
    public static volatile String activeVoteId;

    // Game tracking
    public static volatile String lastGameId;

    public static void handle(Message m) {
        // ===== Auth =====
        if (m instanceof LoginResponse r) {
            if (r.ok) {
                token = r.token;
                userId = r.userId;
                System.out.println("[Client] login ok, uid=" + userId);
                if (onLoginOk != null) { onLoginOk.run(); onLoginOk = null; onLoginFail = null; }
            } else {
                System.out.println("[Client] login failed: " + r.reason);
                if (onLoginFail != null) { onLoginFail.accept(r.reason); onLoginFail = null; onLoginOk = null; }
            }
            return;
        }
        // ===== Lobby =====
        if (m instanceof LobbyListResponse r) {
            System.out.println("== Lobbies ==");
            lastLobbyIdFromList = null;
            lastLobbyPlayers.clear();
            lastLobbySnapshot.clear();
            lastLobbySnapshot.addAll(r.lobbies);
            lastLobbySnapshotDirty.set(true);
            for (var s : r.lobbies) {
                System.out.println("- " + s.name + " [" + s.id + "] players=" + s.players +
                        " vis=" + s.visible + " priv=" + s.isPrivate);
                if (lastLobbyIdFromList == null) lastLobbyIdFromList = s.id;
                lastLobbyPlayers.put(s.id, s.players);
            }
            return;
        }

// ===== Lobby: info =====

        if (m instanceof LobbyInfoResponse r){
            lastLobbyInfo = r;
            System.out.println("[LobbyInfo] " + r.lobbyId + " owner=" + r.ownerNickname + " members=" + r.members.size());
            return;
        }

        if (m instanceof LobbyCreateResponse r) {
            if (r.ok) {
                lastCreatedLobbyId = r.lobbyId;
                System.out.println("Lobby created: " + r.lobbyId);
            } else {
                System.out.println("Create failed: " + r.reason);
            }
            return;
        }

        if (m instanceof LobbyJoinResponse r) {
            System.out.println(r.ok ? ("Joined " + r.lobbyName + " (" + r.lobbyId + ")")
                    : ("Join failed: " + r.reason));
            return;
        }

        if (m instanceof LobbyLeaveResponse r) {
            System.out.println(r.ok ? "Left lobby" : ("Leave failed: " + r.reason));
            return;
        }

        // ===== Game: start / started / presence / shutdown / save & load =====
        if (m instanceof GameStartResponse r) {
            if (r.ok) {
                lastGameId = r.gameId;
                System.out.println("[Client] GameStart OK: gameId=" + r.gameId + " players=" + r.playerIds);
            } else {
                System.out.println("[Client] GameStart FAILED: " + r.reason);
            }
            return;
        }

        if (m instanceof GameStarted g) {
            lastGameId = g.gameId;
            System.out.println("[Client] GameStarted broadcast: id=" + g.gameId + " players=" + g.playerIds);
            return;
        }

        if (m instanceof GamePresence gp) {
            System.out.println("[Presence] user=" + gp.userId + " x=" + gp.x + " y=" + gp.y +
                    " dir=" + gp.direction + " moving=" + gp.moving);
            return;
        }

        if (m instanceof GameShutdown gs) {
            System.out.println("[Client] GameShutdown: " + gs.gameId + " reason=" + gs.reason);
            if (lastGameId != null && lastGameId.equals(gs.gameId)) lastGameId = null;
            return;
        }

        if (m instanceof SaveAndLeaveResponse r) {
            System.out.println("[Client] SaveAndLeave: " + (r.ok ? "OK" : "FAILED: " + r.reason) +
                    " gameId=" + r.gameId);
            return;
        }

        if (m instanceof SavedGamesResponse r) {
            System.out.println("[Client] SavedGames:");
            r.items.forEach(it -> System.out.println("- " + it.gameId + " at " + it.savedAtEpochMs));
            return;
        }

        if (m instanceof LoadGameResponse r) {
            if (r.ok) {
                lastGameId = r.gameId;
                System.out.println("[Client] Load OK: " + r.gameId + " players=" + r.playerIds);
            } else {
                System.out.println("[Client] Load FAILED: " + r.reason);
            }
            return;
        }

        // ===== Voting =====
        if (m instanceof VoteStatus s) {
            activeVoteId = s.voteId;
            String target = (s.targetUserId != null) ? (" target=" + s.targetUserId) : "";
            System.out.println("[VOTE] id=" + s.voteId + " type=" + s.type + target +
                    " yes=" + s.yesCount + " no=" + s.noCount + " / " + s.total +
                    " remain=" + s.remainingMs + "ms");
            return;
        }

        if (m instanceof VoteResult r) {
            System.out.println("[VOTE-RESULT] id=" + r.voteId + " type=" + r.type + " passed=" + r.passed +
                    (r.targetUserId != null ? (" target=" + r.targetUserId) : "") +
                    " reason=" + r.reason);
            if (r.type == VoteType.KICK && r.passed && r.targetUserId != null && r.targetUserId == userId) {
                System.out.println("You were kicked.");
            }
            if (r.type == VoteType.TERMINATE && r.passed) {
                System.out.println("Session terminated by vote.");
            }
            activeVoteId = null;
        }
        if (m instanceof PlayerRemovedFromGame pr) {
            System.out.println("[Client] PlayerRemovedFromGame: game=" + pr.gameId +
                    " user=" + pr.userId + " reason=" + pr.reason);
            if (pr.userId == userId) {
                // اگر خودت اخراج شدی، می‌تونی state لوکال رو ریست کنی
                lastGameId = null;
                // TODO: برگشت به منوی اصلی/لابی در UI واقعی
            }
            return;
        }
    }

}