package com.mypit.gui;

import com.mypit.MyPit;
import com.mypit.Settings;
import com.mypit.feature.LobbyWatcher;
import com.mypit.hud.Hud;
import com.mypit.hud.HudManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;

public class SettingsScreen extends GuiScreen {
    private static final int MENTION = 100, TRADE_SOUND = 101, TRADE_CHECK = 102;
    private static final int ENEMY_ALERT = 103, BAN_NOTICE = 104, NAME_TAG = 105;
    private static final int MOVE = 200, RESET_SESSION = 201, RESET_MYSTIC = 202;
    private static final int COLUMNS = 3, TOP = 24, ACTIONS = 9;

    private boolean confirmMystic;

    @Override
    public void initGui() {
        buttonList.clear();
        int cell = 0;
        for (Hud hud : HudManager.ALL) {
            add(cell, cell, label(hud.title, hud.enabled));
            cell++;
        }
        add(MENTION, cell++, label("이름 부르면 소리", Settings.mentionSound));
        add(TRADE_SOUND, cell++, label("거래 신청 소리", Settings.tradeSound));
        add(TRADE_CHECK, cell++, label("거래 물건 세기", Settings.tradeCheck));
        add(ENEMY_ALERT, cell++, label("적 입장 알림", Settings.enemyAlert));
        add(BAN_NOTICE, cell++, label("정지 알림", Settings.banNotice));
        add(NAME_TAG, cell++, label("이름표 표시", Settings.nameTagMark));
        add(MOVE, cell++, "\u00A7e위치와 크기 바꾸기");
        add(RESET_SESSION, cell++, "이번 판 기록 지우기");
        add(RESET_MYSTIC, cell, confirmMystic ? "\u00A7c한 번 더 누르면 삭제" : "미스틱 기록 지우기");
    }

    private void add(int id, int cell, String text) {
        int rows = (HudManager.ALL.size() + ACTIONS + COLUMNS - 1) / COLUMNS;
        int gap = Math.min(24, (height - TOP - 4) / rows);
        int w = Math.min(130, (width - 16) / COLUMNS);
        int left = (width - COLUMNS * (w + 4)) / 2;
        buttonList.add(new GuiButton(id, left + cell % COLUMNS * (w + 4), TOP + cell / COLUMNS * gap, w, Math.min(20, gap - 1), text));
    }

    private static String label(String name, boolean on) {
        return name + (on ? ": §a켜짐" : ": §c꺼짐");
    }

    @Override
    protected void actionPerformed(GuiButton button) {
        boolean askAgain = false;
        if (button.id < HudManager.ALL.size()) {
            Hud hud = HudManager.ALL.get(button.id);
            hud.enabled = !hud.enabled;
        } else if (button.id == MENTION) {
            Settings.mentionSound = !Settings.mentionSound;
        } else if (button.id == TRADE_SOUND) {
            Settings.tradeSound = !Settings.tradeSound;
        } else if (button.id == TRADE_CHECK) {
            Settings.tradeCheck = !Settings.tradeCheck;
        } else if (button.id == ENEMY_ALERT) {
            Settings.enemyAlert = !Settings.enemyAlert;
        } else if (button.id == BAN_NOTICE) {
            Settings.banNotice = !Settings.banNotice;
        } else if (button.id == NAME_TAG) {
            Settings.nameTagMark = !Settings.nameTagMark;
            LobbyWatcher.refreshNameTags();
        } else if (button.id == MOVE) {
            mc.displayGuiScreen(new MoveScreen());
            return;
        } else if (button.id == RESET_SESSION) {
            MyPit.STATS.resetSession();
        } else if (button.id == RESET_MYSTIC) {
            if (confirmMystic) MyPit.STATS.resetMystic();
            else askAgain = true;
        }
        confirmMystic = askAgain;
        initGui();
    }

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        drawCenteredString(fontRendererObj, "MyPit 설정", width / 2, 9, 0xFFFFFF);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    @Override
    public void onGuiClosed() {
        Settings.save();
    }

    @Override
    public boolean doesGuiPauseGame() {
        return false;
    }
}
