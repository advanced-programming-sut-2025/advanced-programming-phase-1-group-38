// io/github/StardewValley/client/LobbyMenuScreen.java
package io.github.StardewValley.client;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.*;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.utils.Scaling;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import io.github.StardewValley.Main;
import io.github.StardewValley.client.controllers.WorldController;
import io.github.StardewValley.shared.dto.LobbySummary;
import io.github.StardewValley.shared.messages.*;
import io.github.StardewValley.client.views.PlayerMapView;

import java.util.ArrayList;

public class LobbyMenuScreen implements Screen {

    private final Skin skin;
    private Stage stage;

    // Background
    private static final String BG_PATH = "mainmenu/background.png";
    private Texture bgTex;
    private Image bgImage;

    // UI
    private TextField tfName, tfPassword;
    private CheckBox cbVisible, cbPrivate;
    private SelectBox<Integer> sbCapacity;
    private TextButton btnCreate, btnRefresh, btnJoin, btnLeave, btnStart, btnPlay; // ← Play اضافه شد
    private Label gameStatusLbl; // ← وضعیت بازی

    // Recent / Join-by-ID
    private static final long RECENT_WINDOW_MS = 10 * 60 * 1000L;
    private CheckBox cbRecentOnly;
    private TextField tfJoinId;
    private TextButton btnJoinById;

    private List<String> list;           // لیست لابی‌ها
    private List<String> memberList;     // اعضای لابی
    private Label myLobbyLbl, ownerLbl;

    // State
    private boolean loginRequested = false;
    private java.util.List<LobbySummary> snapshot = new ArrayList<>();
    private String myLobbyId = null;

    public LobbyMenuScreen(Skin skin) { this.skin = skin; }

    @Override public void show() {
        ensureNetReady();

        stage = new Stage(new ScreenViewport());
        Gdx.input.setInputProcessor(stage);

        // Background (safe fallback)
        try { bgTex = new Texture(Gdx.files.internal(BG_PATH)); }
        catch (Exception ignore) { bgTex = new Texture(Gdx.files.internal("menu2.png")); }
        bgTex.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);
        bgImage = new Image(bgTex);
        bgImage.setFillParent(true);
        bgImage.setScaling(Scaling.fill);
        stage.addActor(bgImage);

        // Root
        Table root = new Table(skin);
        root.setFillParent(true);
        root.defaults().pad(6);
        stage.addActor(root);

        // Create column
        Table create = new Table(skin); create.defaults().pad(4);
        create.add(new Label("Create Lobby", skin)).left().row();

        tfName = new TextField("My Lobby", skin);
        cbVisible = new CheckBox(" visible", skin); cbVisible.setChecked(true);
        cbPrivate = new CheckBox(" private (password)", skin);
        tfPassword = new TextField("", skin); tfPassword.setMessageText("password"); tfPassword.setDisabled(true);
        cbPrivate.addListener(new ChangeListener(){ @Override public void changed(ChangeEvent e, Actor a){ tfPassword.setDisabled(!cbPrivate.isChecked()); }});
        sbCapacity = new SelectBox<>(skin); sbCapacity.setItems(1,2,3,4); sbCapacity.setSelected(4);
        btnCreate = new TextButton("Create", skin);

        create.add("Name:");      create.add(tfName).width(220).row();
        create.add(cbVisible).colspan(2).left().row();
        create.add(cbPrivate).colspan(2).left().row();
        create.add("Password:");  create.add(tfPassword).width(220).row();
        create.add("Capacity:");  create.add(sbCapacity).row();
        create.add(btnCreate).colspan(2).padTop(8).row();

        // Browser column
        Table browser = new Table(skin); browser.defaults().pad(4);
        browser.add(new Label("Lobbies", skin)).left().row();

        // top row: recent + join-by-id
        Table topRow = new Table(skin);
        cbRecentOnly = new CheckBox("Recent only", skin);
        tfJoinId = new TextField("", skin); tfJoinId.setMessageText("Join by ID (for invisible)");
        btnJoinById = new TextButton("Join by ID", skin);
        topRow.add(cbRecentOnly).left().padRight(10);
        topRow.add(tfJoinId).width(220).padRight(6);
        topRow.add(btnJoinById);
        browser.add(topRow).left().row();

        list = new List<>(skin);
        browser.add(new ScrollPane(list, skin){ { setFadeScrollBars(false);} }).width(430).height(260).row();

        browser.add(new Label("Members", skin)).left().row();
        memberList = new List<>(skin);
        browser.add(new ScrollPane(memberList, skin){ { setFadeScrollBars(false);} }).height(140).growX().row();

        ownerLbl = new Label("Owner: -", skin);
        browser.add(ownerLbl).left().row();

        // Actions
        Table actions = new Table(skin);
        btnRefresh = new TextButton("Refresh", skin);
        btnJoin    = new TextButton("Join selected", skin);
        btnLeave   = new TextButton("Leave my lobby", skin);
        btnStart   = new TextButton("Start game (owner only, >=2)", skin);
        btnPlay    = new TextButton("Play", skin);   // ← دکمه‌ی Play
        gameStatusLbl = new Label("Game: not started", skin);

        actions.add(btnRefresh); actions.add(btnJoin).row();
        actions.add(btnLeave);   actions.add(btnStart).row();
        actions.add(btnPlay).colspan(2).width(220).padTop(4).row();          // ← Play در اکشن‌ها
        actions.add(gameStatusLbl).colspan(2).left().padTop(2).row();        // ← وضعیت بازی
        browser.add(actions).row();

        myLobbyLbl = new Label("My Lobby: -", skin);
        browser.add(myLobbyLbl).left().row();

        root.add(create).top().left();
        root.add(browser).top().right().growX();

        // Listeners
        btnCreate.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                if (ClientMessageHandler.token == null) return;
                LobbyCreateRequest r = new LobbyCreateRequest();
                r.token    = ClientMessageHandler.token;
                r.name     = tfName.getText();
                r.visible  = cbVisible.isChecked();
                r.isPrivate= cbPrivate.isChecked();
                r.password = r.isPrivate ? tfPassword.getText() : null;
                r.capacity = sbCapacity.getSelected();
                GameClient.getInstance().send(r);
            }
        });

        btnRefresh.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                requestListAndInfo();
            }
        });

        btnJoinById.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                if (ClientMessageHandler.token == null) return;
                String id = tfJoinId.getText();
                if (id == null || id.isBlank()) return;
                LobbyJoinRequest r = new LobbyJoinRequest();
                r.token = ClientMessageHandler.token;
                r.lobbyId = id.trim();
                r.password = null;
                GameClient.getInstance().send(r);
                myLobbyId = r.lobbyId;
                GameClient.getInstance().send(new LobbyInfoRequest(ClientMessageHandler.token, myLobbyId));
            }
        });

        cbRecentOnly.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ClientMessageHandler.lastLobbySnapshotDirty.set(true);
            }
        });

        btnJoin.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                if (ClientMessageHandler.token == null) return;

                String sel = list.getSelected();
                if (sel == null) return;
                int lb = sel.indexOf('['), rb = sel.indexOf(']');
                if (lb<0 || rb<0) return;
                String id = sel.substring(lb+1, rb);

                boolean isPriv = snapshot.stream().anyMatch(s -> s.id.equals(id) && s.isPrivate);
                if (isPriv) {
                    stage.addActor(new TextInputDialog("Password:", skin, pass -> {
                        LobbyJoinRequest r = new LobbyJoinRequest();
                        r.token   = ClientMessageHandler.token;
                        r.lobbyId = id;
                        r.password= pass;
                        GameClient.getInstance().send(r);
                        myLobbyId = id;
                        GameClient.getInstance().send(new LobbyInfoRequest(ClientMessageHandler.token, myLobbyId));
                    }).fadeIn());
                    return;
                }

                LobbyJoinRequest r = new LobbyJoinRequest();
                r.token   = ClientMessageHandler.token;
                r.lobbyId = id;
                r.password= null;
                GameClient.getInstance().send(r);
                myLobbyId = id;
                GameClient.getInstance().send(new LobbyInfoRequest(ClientMessageHandler.token, myLobbyId));
            }
        });

        btnLeave.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                if (ClientMessageHandler.token == null) return;
                LobbyLeaveRequest r = new LobbyLeaveRequest();
                r.token = ClientMessageHandler.token;
                GameClient.getInstance().send(r);
                myLobbyId = null;
                ownerLbl.setText("Owner: -");
                memberList.setItems();
                myLobbyLbl.setText("My Lobby: -");
            }
        });

        btnStart.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                ensureNetReady();
                if (ClientMessageHandler.token == null || myLobbyId == null) return;
                GameStartRequest r = new GameStartRequest();
                r.token  = ClientMessageHandler.token;
                r.lobbyId= myLobbyId;
                GameClient.getInstance().send(r);
            }
        });

        // فقط با Play وارد بازی شو
        btnPlay.addListener(new ChangeListener() {
            @Override public void changed(ChangeEvent event, Actor actor) {
                if (ClientMessageHandler.lastGameId == null) return;
                String[] chosenMaps = {
                        "maps/OutdoorMap1.tmx","maps/OutdoorMap1.tmx",
                        "maps/OutdoorMap1.tmx","maps/OutdoorMap1.tmx"
                };
                WorldController wc = new WorldController(chosenMaps);
                Main.getMain().setScreen(new PlayerMapView(wc, 0));
            }
        });

        // رفرش خودکار هر 2 ثانیه
        stage.addAction(Actions.forever(Actions.sequence(
                Actions.delay(2f),
                Actions.run(this::requestListAndInfo)
        )));

        // اولین رفرش
        requestListAndInfo();

        // در شروع: Play غیرفعال
        btnPlay.setDisabled(true);
        gameStatusLbl.setText("Game: not started");
    }

    @Override public void render(float delta) {
        Gdx.gl.glClearColor(0.08f,0.08f,0.1f,1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        ensureNetReady();

        // اگر Create پاسخ گرفتیم، myLobbyId را ست و Info بگیر
        if (myLobbyId == null && ClientMessageHandler.lastCreatedLobbyId != null) {
            myLobbyId = ClientMessageHandler.lastCreatedLobbyId;
            if (ClientMessageHandler.token != null) {
                GameClient.getInstance().send(new LobbyInfoRequest(ClientMessageHandler.token, myLobbyId));
            }
        }

        // فعال/غیرفعال‌سازی دکمه‌ها
        boolean loggedIn = (ClientMessageHandler.token != null);
        btnCreate.setDisabled(!loggedIn);
        btnJoin.setDisabled(!loggedIn);
        btnJoinById.setDisabled(!loggedIn);
        btnLeave.setDisabled(!loggedIn);
        btnStart.setDisabled(!loggedIn || myLobbyId==null);

        // وضعیت بازی و Play:
        if (ClientMessageHandler.lastGameId != null) {
            btnPlay.setDisabled(false);
            gameStatusLbl.setText("Game: started (id=" + ClientMessageHandler.lastGameId + ")");
        } else {
            btnPlay.setDisabled(true);
            gameStatusLbl.setText("Game: not started");
        }

        // بروزرسانی لیست لابی‌ها (با فیلتر recent در صورت نیاز)
        if (ClientMessageHandler.lastLobbySnapshotDirty.compareAndSet(true, false)) {
            snapshot = new ArrayList<>(ClientMessageHandler.lastLobbySnapshot);

            if (cbRecentOnly != null && cbRecentOnly.isChecked()) {
                long now = System.currentTimeMillis();
                snapshot.removeIf(s -> s.createdAtEpochMs > 0 && (now - s.createdAtEpochMs) > RECENT_WINDOW_MS);
                snapshot.sort((a,b) -> Long.compare(b.createdAtEpochMs, a.createdAtEpochMs));
            }

            ArrayList<String> items = new ArrayList<>();
            for (LobbySummary s : snapshot) {
                items.add(String.format("%s [%s] (p=%d/%d)%s%s",
                        s.name, s.id, s.players, s.capacity,
                        s.visible ? "" : " /invisible",
                        s.isPrivate ? " /private" : ""));
            }
            list.setItems(items.toArray(new String[0]));
        }

        // نمایش اعضا/مالک لابی من + فعال/غیرفعال کردن Start
        if (ClientMessageHandler.lastLobbyInfo != null &&
                myLobbyId != null &&
                myLobbyId.equals(ClientMessageHandler.lastLobbyInfo.lobbyId)) {

            var info = ClientMessageHandler.lastLobbyInfo;
            myLobbyLbl.setText("My Lobby: " + info.lobbyId + " | members=" + info.members.size());
            ownerLbl.setText("Owner: " + info.ownerNickname + " (#" + info.ownerId + ")");

            ArrayList<String> memItems = new ArrayList<>();
            for (LobbyInfoResponse.Member m : info.members) {
                memItems.add(m.nickname + " (#" + m.userId + ")" + (m.userId==info.ownerId ? "  [owner]" : ""));
            }
            memberList.setItems(memItems.toArray(new String[0]));

            boolean amOwner = (info.ownerId == ClientMessageHandler.userId);
            boolean canStart = amOwner && info.members.size() >= 2;
            btnStart.setDisabled(!canStart);
        }

        stage.act(delta);
        stage.draw();
    }

    @Override public void resize(int w, int h){ stage.getViewport().update(w,h,true); }
    @Override public void pause() {}
    @Override public void resume() {}
    @Override public void hide() { dispose(); }

    @Override public void dispose() {
        if (stage != null) stage.dispose();
        if (bgTex != null) bgTex.dispose();
    }

    // ---------------------------- helpers ---------------------------- //
    private void ensureNetReady() {
        var gc = GameClient.getInstance();
        if (!gc.isConnected()) {
            try { gc.connect(io.github.StardewValley.shared.Net.HOST); }
            catch (Exception e) { Gdx.app.error("NET","Connect failed", e); }
        }
        if (ClientMessageHandler.token == null && !loginRequested) {
            loginRequested = true;
            String nick;
            if (!UserContext.isGuest && UserContext.preferredUsername != null && !UserContext.preferredUsername.isBlank()) {
                nick = UserContext.preferredUsername;    // ← نام واقعی کاربر
            } else {
                nick = "guest-" + (System.currentTimeMillis()%100000); // ← مهمان یکتا
            }
            gc.send(new LoginRequest(nick));
        }
    }

    private void requestListAndInfo() {
        GameClient.getInstance().send(new LobbyListRequest());
        if (ClientMessageHandler.token != null && myLobbyId != null) {
            GameClient.getInstance().send(new LobbyInfoRequest(ClientMessageHandler.token, myLobbyId));
        }
    }

    /* Dialog ساده‌ی پسورد لابی خصوصی */
    private static class TextInputDialog extends Window {
        public TextInputDialog(String prompt, Skin skin, java.util.function.Consumer<String> onOk) {
            super("Private Lobby", skin);
            defaults().pad(6);
            Label l = new Label(prompt, skin);
            final TextField tf = new TextField("", skin);
            TextButton ok = new TextButton("OK", skin);
            TextButton cancel = new TextButton("Cancel", skin);
            add(l).left().row();
            add(tf).width(220).row();
            Table row = new Table(skin); row.add(ok); row.add(cancel);
            add(row); pack(); setModal(true); setMovable(false);

            ok.addListener(new ChangeListener(){ @Override public void changed(ChangeEvent event, Actor actor){
                onOk.accept(tf.getText()); remove();
            }});
            cancel.addListener(new ChangeListener(){ @Override public void changed(ChangeEvent event, Actor actor){ remove(); }});
        }
        public TextInputDialog fadeIn(){
            getColor().a=0f; addAction(Actions.fadeIn(0.2f));
            setPosition((Gdx.graphics.getWidth()-getWidth())/2f, (Gdx.graphics.getHeight()-getHeight())/2f);
            return this;
        }
    }
}