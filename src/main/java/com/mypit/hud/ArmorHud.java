package com.mypit.hud;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/** 내가 입은 갑옷과 손에 든 물건의 남은 내구도. */
public class ArmorHud extends Hud {
    private static final int ROW = 17;

    public ArmorHud(float relX, float relY) {
        super("armor", "내 갑옷", false, relX, relY);
    }

    @Override
    protected void draw(boolean preview) {
        List<ItemStack> items = new ArrayList<>();
        for (int i = 3; i >= 0; i--) {
            ItemStack armor = mc.thePlayer.inventory.armorInventory[i];
            if (armor != null) items.add(armor);
        }
        if (mc.thePlayer.getHeldItem() != null) items.add(mc.thePlayer.getHeldItem());
        if (items.isEmpty() && preview) {
            items.add(new ItemStack(Items.iron_chestplate));
            items.add(new ItemStack(Items.diamond_sword));
        }

        int widest = items.isEmpty() ? 0 : 16;
        int y = 0;
        for (ItemStack item : items) {
            GlStateManager.enableDepth();
            RenderHelper.enableGUIStandardItemLighting();
            mc.getRenderItem().renderItemAndEffectIntoGUI(item, 0, y);
            RenderHelper.disableStandardItemLighting();
            GlStateManager.disableDepth();
            if (item.isItemStackDamageable()) {
                String left = String.valueOf(item.getMaxDamage() - item.getItemDamage());
                mc.fontRendererObj.drawStringWithShadow(left, 19, y + 4, 0xFFFFFF);
                widest = Math.max(widest, 19 + mc.fontRendererObj.getStringWidth(left));
            }
            GlStateManager.enableDepth();
            y += ROW;
        }
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        width = widest;
        height = y;
    }
}
