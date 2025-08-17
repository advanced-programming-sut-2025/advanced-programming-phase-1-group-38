package io.github.StardewValley.shared.messages;

import java.io.Serializable;

public class LoginRequest extends Message implements Serializable {
    public String username;
    public LoginRequest() {}
    public LoginRequest(String username) { this.username = username; }
}