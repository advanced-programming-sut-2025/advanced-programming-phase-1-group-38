// io/github/StardewValley/shared/messages/LobbyInfoResponse.java
package io.github.StardewValley.shared.messages;

import java.util.List;

public class LobbyInfoResponse extends Message {
    public String lobbyId;
    public int ownerId;
    public String ownerNickname;
    public List<Member> members;

    public static class Member {
        public int userId;
        public String nickname;
        public Member(){}
        public Member(int userId, String nickname){ this.userId = userId; this.nickname = nickname; }
    }
}