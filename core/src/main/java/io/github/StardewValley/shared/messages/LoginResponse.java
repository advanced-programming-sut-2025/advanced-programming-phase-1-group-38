package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LoginResponse extends Message implements Serializable {
    public boolean ok;
    public String token;
    public int userId;
    public String reason;

    public LoginResponse() {}
    public static LoginResponse ok(String token, int userId) {
        LoginResponse r = new LoginResponse(); r.ok = true; r.token = token; r.userId = userId; return r;
    }
    public static LoginResponse fail(String reason) {
        LoginResponse r = new LoginResponse(); r.ok = false; r.reason = reason; return r;
    }
}