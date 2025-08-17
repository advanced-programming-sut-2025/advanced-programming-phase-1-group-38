package io.github.StardewValley.server;

import com.esotericsoftware.kryonet.Connection;
import io.github.StardewValley.server.service.GameService;
import io.github.StardewValley.server.service.LobbyService;
import io.github.StardewValley.server.service.SessionService;
import io.github.StardewValley.server.service.VoteService;
import io.github.StardewValley.shared.messages.*;

import java.util.*;

public class ServerMessageHandler {

  private final Map<Integer, ClientConnection> clients;
  private final SessionService sessions;
  private final LobbyService lobbies;
  private final VoteService votes;
  private final GameServer server;
  private final GameService games;

  public ServerMessageHandler(Map<Integer, ClientConnection> clients,
                              SessionService sessions,
                              LobbyService lobbies,
                              VoteService votes,
                              GameServer server,
                              GameService games) {
    this.clients = clients;
    this.sessions = sessions;
    this.lobbies = lobbies;
    this.votes = votes;
    this.server = server;
    this.games = games;
  }

  private ClientConnection get(Connection c) { return clients.get(c.getID()); }

  public void handle(Connection c, Object obj) {
    if (!(obj instanceof Message m)) return;

    // ---------- Login ----------
    // ---------- Login ----------
    if (m instanceof LoginRequest req) {
      String raw = (req.username == null) ? "" : req.username.trim();
      if (raw.isEmpty()) { get(c).send(LoginResponse.fail("empty username")); return; }

      int userId = raw.hashCode();           // هنوز از نام خام برای uid استفاده می‌کنیم
      String token = sessions.issue(userId);

      // نامِ قابل نمایش: اگر مهمان است، فقط "guest" نشان بده
      String display = raw.toLowerCase().startsWith("guest") ? "guest" : raw;
      sessions.setName(userId, display);     // << نامی که در لابی نشان داده می‌شود

      ClientConnection cc = get(c);
      cc.setUserId(userId);
      cc.send(LoginResponse.ok(token, userId));
      return;
    }

    // ---------- Lobby: Info ----------
    if (m instanceof LobbyInfoRequest r) {
      if (r.token == null || !sessions.validate(r.token)) return;

      int uid = sessions.userOf(r.token);
      LobbyService.Lobby lob = (r.lobbyId != null)
              ? lobbies.all().stream().filter(x -> x.id.equals(r.lobbyId)).findFirst().orElse(null)
              : lobbies.lobbyOfUser(uid);
      if (lob == null) return;

      LobbyInfoResponse resp = new LobbyInfoResponse();
      resp.lobbyId = lob.id;
      resp.ownerId = lob.ownerId;
      resp.ownerNickname = sessions.nameOf(lob.ownerId);

      ArrayList<LobbyInfoResponse.Member> ml = new ArrayList<>();
      for (Integer mUid : lob.members()) {
        ml.add(new LobbyInfoResponse.Member(mUid, sessions.nameOf(mUid)));
      }
      resp.members = ml;

      get(c).send(resp);
      return;
    }

    // ---------- Heartbeat ----------
    if (m instanceof Heartbeat hb) {
      if (hb.token != null && sessions.validate(hb.token)) sessions.touch(hb.token);
      return;
    }

    // ---------- Lobby: List ----------
    if (m instanceof LobbyListRequest) {
      LobbyListResponse resp = new LobbyListResponse();
      resp.lobbies = lobbies.summaries(); // summaries خودش cleanupStale را صدا می‌زند
      get(c).send(resp);
      return;
    }

    // ---------- Lobby: Create ----------
    if (m instanceof LobbyCreateRequest r) {
      ClientConnection cc = get(c);
      LobbyCreateResponse resp = new LobbyCreateResponse();
      if (r.token == null || !sessions.validate(r.token)) {
        resp.ok = false; resp.reason = "unauthorized"; cc.send(resp); return;
      }
      int userId = sessions.userOf(r.token);
      LobbyService.Lobby l = lobbies.create(r.name, r.visible, r.isPrivate, r.capacity, r.password, userId);

      resp.ok = true; resp.lobbyId = l.id;
      cc.send(resp);
      server.broadcastLobbyList(); // به همه لیست بفرست
      return;
    }

    // ---------- Lobby: Join ----------
    if (m instanceof LobbyJoinRequest r) {
      ClientConnection cc = get(c);
      LobbyJoinResponse resp = new LobbyJoinResponse();
      if (r.token == null || !sessions.validate(r.token)) {
        resp.ok = false; resp.reason = "unauthorized"; cc.send(resp); return;
      }
      int userId = sessions.userOf(r.token);
      boolean ok = lobbies.join(userId, r.lobbyId, r.password);

      resp.ok = ok;
      if (ok) {
        LobbyService.Lobby l = lobbies.lobbyOfUser(userId);
        resp.lobbyId = l.id; resp.lobbyName = l.name;
      } else {
        resp.reason = "join failed (id/pass/capacity)";
      }
      cc.send(resp);
      if (ok) server.broadcastLobbyList();
      return;
    }

    // ---------- Lobby: Leave ----------
    if (m instanceof LobbyLeaveRequest) {
      ClientConnection cc = get(c);
      LobbyLeaveResponse resp = new LobbyLeaveResponse();
      if (m.token == null || !sessions.validate(m.token)) {
        resp.ok = false; resp.reason = "unauthorized"; cc.send(resp); return;
      }
      int userId = sessions.userOf(m.token);
      lobbies.leave(userId);           // اگر خالی شد حذف، اگر ادمین رفت جانشین تعیین می‌شود
      resp.ok = true;
      cc.send(resp);
      server.broadcastLobbyList();     // ⬅️ UI به‌روز شود
      return;
    }

    // ---------- Game: Start ----------
    if (m instanceof GameStartRequest r) {
      ClientConnection cc = get(c);
      GameStartResponse resp = new GameStartResponse();

      if (r.token == null || !sessions.validate(r.token)) {
        resp.ok = false; resp.reason = "unauthorized"; cc.send(resp); return;
      }

      int uid = sessions.userOf(r.token);
      LobbyService.Lobby l = lobbies.lobbyOfUser(uid);
      if (l == null || !Objects.equals(l.id, r.lobbyId)) {
        resp.ok = false; resp.reason = "not in lobby"; cc.send(resp); return;
      }
      if (l.ownerId != uid) { resp.ok = false; resp.reason = "only admin"; cc.send(resp); return; }
      if (l.members().size() < 2) { resp.ok = false; resp.reason = "need >=2 players"; cc.send(resp); return; }

      var g = games.createGame(l.members());
      resp.ok = true; resp.gameId = g.id; resp.playerIds = new ArrayList<>(g.players);
      cc.send(resp);

      server.broadcastToUsers(l.members(), new GameStarted(g.id, new ArrayList<>(g.players)));

      lobbies.close(l.id);            // لابی بسته شود
      server.broadcastLobbyList();
      return;
    }

    // ---------- Game: Presence Relay ----------
    if (m instanceof GamePresence gp) {
      if (gp.token == null || !sessions.validate(gp.token)) return;
      var g = games.get(gp.gameId);
      if (g == null) return;
      for (Integer uid : g.players) {
        if (uid != gp.userId) {
          clients.values().stream()
                  .filter(cx -> cx.getUserId() == uid)
                  .findFirst()
                  .ifPresent(cx -> cx.send(gp));
        }
      }
      return;
    }

    // ---------- Game: Save & Leave ----------
    if (m instanceof SaveAndLeaveRequest r) {
      ClientConnection cc = get(c);
      SaveAndLeaveResponse resp = new SaveAndLeaveResponse();
      if (r.token == null || !sessions.validate(r.token)) {
        resp.ok = false; resp.reason = "unauthorized"; cc.send(resp); return;
      }

      boolean ok = games.save(r.gameId, "Saved by " + sessions.userOf(r.token));
      resp.ok = ok; resp.gameId = r.gameId; resp.reason = ok ? null : "save failed";
      cc.send(resp);

      var g = games.get(r.gameId);
      if (g != null) {
        server.broadcastToUsers(g.players, new GameShutdown(r.gameId, "save & leave"));
        games.terminate(r.gameId);
      }
      server.broadcastLobbyList();
      return;
    }

    // ---------- Game: Saved List ----------
    if (m instanceof SavedGamesRequest r) {
      ClientConnection cc = get(c);
      if (r.token == null || !sessions.validate(r.token)) return;
      SavedGamesResponse resp = new SavedGamesResponse();
      resp.items = games.listSaves();
      cc.send(resp);
      return;
    }

    // ---------- Game: Load ----------
    if (m instanceof LoadGameRequest r) {
      ClientConnection cc = get(c);
      if (r.token == null || !sessions.validate(r.token)) {
        LoadGameResponse x = new LoadGameResponse();
        x.ok = false; x.reason = "unauthorized"; cc.send(x); return;
      }
      LoadGameResponse lr = games.load(r.gameId);
      cc.send(lr);
      if (lr.ok) {
        server.broadcastToUsers(lr.playerIds, new GameStarted(lr.gameId, lr.playerIds));
      }
      return;
    }

    // ---------- Voting: Start ----------
    if (m instanceof VoteStartRequest r) {
      if (r.token == null || !sessions.validate(r.token)) return;
      int uid = sessions.userOf(r.token);

      // 1) داخل بازی؟
      GameService.GameWrapper g = games.userGame(uid);
      if (g != null) {
        Set<Integer> participants = new HashSet<>(g.players);
        VoteService.Callbacks cb = new VoteService.Callbacks() {
          @Override public void onKick(int targetUserId) {
            games.removePlayer(g.id, targetUserId);
            server.broadcastToUsers(participants,
                    new PlayerRemovedFromGame(g.id, targetUserId, "kicked by vote"));
          }
          @Override public void onTerminate() {
            server.broadcastToUsers(participants, new GameShutdown(g.id, "terminated by vote"));
            games.terminate(g.id);
          }
          @Override public void broadcast(Message msg) { server.broadcastToUsers(participants, msg); }
        };
        Integer target = (r.type == VoteType.KICK) ? r.targetUserId : null;
        votes.start(g.id, participants, cb, r.type, uid, target);
        return;
      }

      // 2) داخل لابی؟
      LobbyService.Lobby lob = lobbies.lobbyOfUser(uid);
      if (lob != null) {
        Set<Integer> participants = new HashSet<>(lob.members());
        VoteService.Callbacks cb = new VoteService.Callbacks() {
          @Override public void onKick(int targetUserId) {
            lobbies.kick(lob.id, targetUserId);
            server.broadcastLobbyList();
          }
          @Override public void onTerminate() {
            lobbies.close(lob.id);          // لابی بسته شود
            server.broadcastLobbyList();
          }
          @Override public void broadcast(Message msg) {
            server.broadcastToUsers(lob.members(), msg);
          }
        };
        Integer target = (r.type == VoteType.KICK) ? r.targetUserId : null;
        votes.start(lob.id, participants, cb, r.type, uid, target);
      }
      return;
    }

    // ---------- Voting: Cast ----------
    if (m instanceof VoteCast r) {
      if (m.token == null || !sessions.validate(m.token)) return;
      int uid = sessions.userOf(m.token);

      LobbyService.Lobby lob = lobbies.lobbyOfUser(uid);
      if (lob != null) { votes.cast(lob.id, r.voteId, uid, r.yes); return; }

      GameService.GameWrapper g = games.userGame(uid);
      if (g != null) { votes.cast(g.id, r.voteId, uid, r.yes); }
      return;
    }
  }
}