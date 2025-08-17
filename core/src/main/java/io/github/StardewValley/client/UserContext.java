// io/github/StardewValley/client/UserContext.java
package io.github.StardewValley.client;

public class UserContext {
    public static volatile String preferredUsername = null; // اگر کاربر لاگین کرده باشد پر می‌شود
    public static volatile boolean isGuest = true;

    public static void setUser(String username){
        preferredUsername = username;
        isGuest = false;
    }
    public static void setGuest(){
        preferredUsername = null;
        isGuest = true;
    }
}