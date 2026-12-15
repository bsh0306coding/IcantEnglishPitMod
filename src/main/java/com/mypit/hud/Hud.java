package com.mypit.hud;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;

/** 화면에 띄우는 정보 한 칸. 위치는 화면 크기에 대한 비율로 기억한다. */
public abstract class Hud {
    public static final float MIN_SCALE = 0.5F;
    public static final float MAX_SCALE = 2.0F;

    protected final Minecraft mc = Minecraft.getMinecraft();
    public final String id;
    public final String title;
    public final boolean onlyInPit;
    public boolean enabled = true;
    public float relX;
    public float relY;
    public float scale = 1.0F;
    protected int width;
    protected int height;

    protected Hud(String id, String title, boolean onlyInPit, float relX, float relY) {
        this.id = id;
        this.title = title;
        this.onlyInPit = onlyInPit;
        this.relX = relX;
        this.relY = relY;
    }

    /** 왼쪽 위를 (0, 0)으로 그리고 width, height를 채운다. preview면 예시 값을 보여 준다. */
    protected abstract void draw(boolean preview);

    public int left(int screenWidth) {
        return Math.max(0, Math.min(Math.round(relX * screenWidth), screenWidth - scaledWidth()));
    }

    public int top(int screenHeight) {
        return Math.max(0, Math.min(Math.round(relY * screenHeight), screenHeight - scaledHeight()));
    }

    public int scaledWidth() {
        return Math.round(width * scale);
    }

    public int scaledHeight() {
        return Math.round(height * scale);
    }

    public void render(int screenWidth, int screenHeight, boolean preview) {
        int x = left(screenWidth);
        int y = top(screenHeight);
        if (preview) Gui.drawRect(x - 2, y - 2, x + scaledWidth() + 2, y + scaledHeight() + 2, 0x60FFFFFF);
        GlStateManager.pushMatrix();
        GlStateManager.translate((float) x, (float) y, 0.0F);
        GlStateManager.scale(scale, scale, 1.0F);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        draw(preview);
        GlStateManager.popMatrix();
    }

    public boolean contains(int mouseX, int mouseY, int screenWidth, int screenHeight) {
        int x = left(screenWidth);
        int y = top(screenHeight);
        return mouseX >= x - 2 && mouseX <= x + scaledWidth() + 2 && mouseY >= y - 2 && mouseY <= y + scaledHeight() + 2;
    }

    public void moveTo(int x, int y, int screenWidth, int screenHeight) {
        relX = Math.max(0, Math.min(x, screenWidth - scaledWidth())) / (float) screenWidth;
        relY = Math.max(0, Math.min(y, screenHeight - scaledHeight())) / (float) screenHeight;
    }
}
