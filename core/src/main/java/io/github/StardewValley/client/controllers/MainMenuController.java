package io.github.StardewValley.client.controllers;

import io.github.StardewValley.Main;
import io.github.StardewValley.client.models.GameAssetManager;
import io.github.StardewValley.client.views.AuthView;
import io.github.StardewValley.client.views.MainMenu;
import io.github.StardewValley.client.views.PlayerMapView;
import io.github.StardewValley.client.views.ProfileMenu;

public class MainMenuController {
    private MainMenu view;

    public void setView(MainMenu view) {
        this.view = view;
    }

    public void handleButtons() {
        if (view.getProfileButton().isPressed()) {
            Main.getMain().setScreen(new ProfileMenu(new ProfileMenuController(), GameAssetManager.getGameAssetManager().getDefaultSkin()));
        }

        if (view.getPlayButton().isPressed()) {
            String[] chosenMaps = {"maps/OutdoorMap1.tmx", "maps/OutdoorMap1.tmx", "maps/OutdoorMap1.tmx", "maps/OutdoorMap1.tmx"};
            WorldController wc = new WorldController(chosenMaps);
            Main.getMain().setScreen(new PlayerMapView(wc, 0));
        }

        if (view.getLobbyButton().isPressed()) {
            var net = io.github.StardewValley.client.GameClient.getInstance();
            if (!net.isConnected()) {
                try { net.connect(io.github.StardewValley.shared.Net.HOST); } catch (Exception e) { e.printStackTrace(); }
            }
            if (io.github.StardewValley.client.ClientMessageHandler.token == null) {
                net.send(new io.github.StardewValley.shared.messages.LoginRequest("guest-" + (System.currentTimeMillis()%10000)));
            }
            Main.getMain().setScreen(new io.github.StardewValley.client.LobbyMenuScreen(
                    GameAssetManager.getGameAssetManager().getDefaultSkin()
            ));
        }

        if (view.getLogoutButton().isPressed()) {
            Main.getMain().setScreen(new AuthView(new AuthController(), GameAssetManager.getGameAssetManager().getAuthSkin()));
        }
    }
}
