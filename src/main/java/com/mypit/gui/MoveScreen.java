package com.mypit.gui;

import com.mypit.Settings;
import com.mypit.hud.Hud;
import com.mypit.hud.HudManager;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Mouse;

import java.io.IOException;

/** 끌어서 옮기고, 마우스 휠로 크기를 바꾼다. */
public class MoveScreen extends GuiScreen {
    private Hud dragging;
    private int grabX;
    private int grabY;

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        drawDefaultBackground();
        for (Hud hud : HudManager.ALL) {
            if (hud.enabled) hud.render(width, height, true);
        }
        Hud target = dragging != null ? dragging : find(mouseX, mouseY);
        String help = target == null ? "끌어서 옮기기  /  휠로 크기 바꾸기  /  Esc로 저장" : target.title;
        drawCenteredString(fontRendererObj, help, width / 2, height / 2, 0xFFFF55);
        super.drawScreen(mouseX, mouseY, partialTicks);
    }

    private Hud find(int mouseX, int mouseY) {
        for (int i = HudManager.ALL.size() - 1; i >= 0; i--) {
            Hud hud = HudManager.ALL.get(i);
            if (hud.enabled && hud.contains(mouseX, mouseY, width, height)) return hud;
        }
        return null;
    }

    @Override
    protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
        super.mouseClicked(mouseX, mouseY, button);
        if (button != 0) return;
        dragging = find(mouseX, mouseY);
        if (dragging != null) {
            grabX = mouseX - dragging.left(width);
            grabY = mouseY - dragging.top(height);
        }
    }

    @Override
    protected void mouseClickMove(int mouseX, int mouseY, int button, long heldFor) {
        if (dragging != null) dragging.moveTo(mouseX - grabX, mouseY - grabY, width, height);
    }

    @Override
    protected void mouseReleased(int mouseX, int mouseY, int state) {
        super.mouseReleased(mouseX, mouseY, state);
        dragging = null;
    }

    @Override
    public void handleMouseInput() throws IOException {
        super.handleMouseInput();
        int wheel = Mouse.getEventDWheel();
        if (wheel == 0) return;
        int mouseX = Mouse.getEventX() * width / mc.displayWidth;
        int mouseY = height - Mouse.getEventY() * height / mc.displayHeight - 1;
        Hud hud = find(mouseX, mouseY);
        if (hud == null) return;
        hud.scale = Math.max(Hud.MIN_SCALE, Math.min(Hud.MAX_SCALE, hud.scale + (wheel > 0 ? 0.1F : -0.1F)));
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
