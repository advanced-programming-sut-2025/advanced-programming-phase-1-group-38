package io.github.StardewValley.client.controllers;

import io.github.StardewValley.Main;
import io.github.StardewValley.client.LobbyMenuScreen;
import io.github.StardewValley.client.UserContext;
import io.github.StardewValley.client.models.GameAssetManager;
import io.github.StardewValley.client.views.AuthView;
import io.github.StardewValley.client.views.LoginMenu;
import io.github.StardewValley.client.views.MainMenu;
import io.github.StardewValley.client.views.RegisterView;

public class AuthController {
    private AuthView view;

    public void setView(AuthView view) {
        this.view = view;
    }

    public void initListeners() {
        if (view != null) {
            if (view.getLoginButton().isChecked()) {
                Main.getMain().getScreen().dispose();
                Main.getMain().setScreen(new LoginMenu(new LoginController(), GameAssetManager.getGameAssetManager().getDefaultSkin()));
            }

            if (view.getSignupButton().isChecked()) {
                Main.getMain().getScreen().dispose();
                Main.getMain().setScreen(new RegisterView(new RegisterController(), GameAssetManager.getGameAssetManager().getDefaultSkin()));
            }

            // AuthController.java
            if (view.getGuestButton().isPressed()) {
                UserContext.setGuest(); // ← همین‌جا
                Main.getMain().getScreen().dispose();
                Main.getMain().setScreen(new MainMenu(new MainMenuController(), GameAssetManager.getGameAssetManager().getDefaultSkin()));
            }
        }
    }
}
