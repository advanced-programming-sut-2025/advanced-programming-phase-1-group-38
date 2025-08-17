package io.github.StardewValley.server.service;

import io.github.StardewValley.shared.messages.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;

public class VoteService {

    public static final long DEFAULT_DURATION_MS = 30_000; // 30s
    private static final double MAJORITY = 0.5; // strict > total * 0.5

    public interface Callbacks {
        void onKick(int targetUserId);
        void onTerminate();
        void broadcast(Message msg);
    }

    public static final class VoteSession {
        public final String contextId; // مثلا lobbyId یا gameId
        public final String id;        // voteId
        public final VoteType type;
        public final int initiatorId;
        public final Integer targetUserId; // nullable
        public final long startedAt;
        public final long durationMs;
        public final Set<Integer> participants;
        public final Map<Integer, Boolean> votes = new ConcurrentHashMap<>();
        public final Callbacks callbacks;

        public VoteSession(String contextId, String id, VoteType type, int initiatorId,
                           Integer targetUserId, long startedAt, long durationMs,
                           Set<Integer> participants, Callbacks callbacks) {
            this.contextId = contextId;
            this.id = id;
            this.type = type;
            this.initiatorId = initiatorId;
            this.targetUserId = targetUserId;
            this.startedAt = startedAt;
            this.durationMs = durationMs;
            this.participants = participants;
            this.callbacks = callbacks;
        }
    }

    // در هر context (لابی/بازی) فقط یک رأی فعال
    private final Map<String, VoteSession> active = new ConcurrentHashMap<>();

    public synchronized VoteSession start(String contextId,
                                          Set<Integer> participants,
                                          Callbacks callbacks,
                                          VoteType type,
                                          int initiatorId,
                                          Integer targetUserId) {
        if (active.containsKey(contextId)) return null; // رأی فعال داریم
        String voteId = UUID.randomUUID().toString().substring(0, 8);
        VoteSession vs = new VoteSession(
                contextId, voteId, type, initiatorId, targetUserId,
                System.currentTimeMillis(), DEFAULT_DURATION_MS, participants, callbacks
        );
        // رأی starter را به صورت خودکار YES نمی‌زنیم؛ کاربر باید رأی دهد
        active.put(contextId, vs);
        publishStatus(vs);
        return vs;
    }

    public synchronized void cast(String contextId, String voteId, int userId, boolean yes) {
        VoteSession vs = active.get(contextId);
        if (vs == null || !Objects.equals(vs.id, voteId)) return;
        if (!vs.participants.contains(userId)) return;

        vs.votes.put(userId, yes);
        publishStatus(vs);
        checkFinishByMajority(vs);
    }

    public void pollTimeouts() {
        long now = System.currentTimeMillis();
        for (VoteSession vs : new ArrayList<>(active.values())) {
            long remain = remainingMs(vs, now);
            if (remain <= 0) finish(vs, passedByMajority(vs));
        }
    }

    private void publishStatus(VoteSession vs) {
        VoteStatus st = new VoteStatus();
        st.voteId = vs.id;
        st.type = vs.type;
        st.initiatorId = vs.initiatorId;
        st.targetUserId = vs.targetUserId;
        st.total = vs.participants.size();
        st.yesCount = (int) vs.votes.values().stream().filter(Boolean::booleanValue).count();
        st.noCount = vs.votes.size() - st.yesCount;
        st.remainingMs = remainingMs(vs, System.currentTimeMillis());
        vs.callbacks.broadcast(st);
    }

    private long remainingMs(VoteSession vs, long now) {
        long elapsed = now - vs.startedAt;
        long remain = vs.durationMs - elapsed;
        return Math.max(0, remain);
    }

    private boolean passedByMajority(VoteSession vs) {
        int total = vs.participants.size();
        int yes = (int) vs.votes.values().stream().filter(Boolean::booleanValue).count();
        // strict majority: yes > total * 0.5
        return yes > (int)(total * MAJORITY);
    }

    private void checkFinishByMajority(VoteSession vs) {
        if (passedByMajority(vs)) {
            finish(vs, true);
        } else if (vs.votes.size() == vs.participants.size()) {
            finish(vs, false);
        }
    }

    private synchronized void finish(VoteSession vs, boolean passed) {
        if (!active.containsKey(vs.contextId)) return;
        active.remove(vs.contextId);

        VoteResult res = new VoteResult();
        res.voteId = vs.id;
        res.type = vs.type;
        res.passed = passed;
        res.targetUserId = vs.targetUserId;
        res.reason = passed ? "majority" : "rejected/timeout";
        vs.callbacks.broadcast(res);

        if (passed) {
            if (vs.type == VoteType.KICK && vs.targetUserId != null) {
                vs.callbacks.onKick(vs.targetUserId);
            } else if (vs.type == VoteType.TERMINATE) {
                vs.callbacks.onTerminate();
            }
        }
    }
}