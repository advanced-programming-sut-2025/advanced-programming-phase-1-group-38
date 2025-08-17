package io.github.StardewValley.client.views;

public interface View {
    void show();
    void hide();
    void act(float delta);
    void dispose();
}
