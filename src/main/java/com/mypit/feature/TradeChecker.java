package com.mypit.feature;

import com.mypit.PitWorld;
import com.mypit.Settings;
import com.mypit.core.PitChat;
import com.mypit.core.TradeItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.inventory.GuiChest;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.inventory.ContainerChest;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiScreenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** 거래 창에 상대가 올린 물건 개수를 적어 준다. 누르는 일은 절대 대신하지 않는다. */
public class TradeChecker {
    private static final int[] OTHER_SIDE = {5, 6, 7, 8, 14, 15, 16, 17};
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onDraw(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (!Settings.tradeCheck || !PitWorld.isInPit() || !(event.gui instanceof GuiChest)) return;
        Object container = ((GuiChest) event.gui).inventorySlots;
        if (!(container instanceof ContainerChest)) return;
        IInventory chest = ((ContainerChest) container).getLowerChestInventory();
        String title = PitChat.stripColors(chest.getName()).trim();
        if (!title.startsWith("You") || !title.endsWith("Other") || chest.getSizeInventory() < 18) return;

        Map<TradeItem, Integer> offered = new EnumMap<>(TradeItem.class);
        int unknown = 0;
        for (int slot : OTHER_SIDE) {
            ItemStack stack = chest.getStackInSlot(slot);
            if (stack == null) continue;
            TradeItem item = TradeItem.fromItemName(stack.getDisplayName());
            if (item == null) unknown += stack.stackSize;
            else offered.merge(item, stack.stackSize, Integer::sum);
        }
        draw(event.gui.width, describe(offered, unknown));
    }

    private static List<String> describe(Map<TradeItem, Integer> offered, int unknown) {
        List<String> lines = new ArrayList<>();
        StringBuilder all = new StringBuilder("§f상대가 올린 것: ");
        if (offered.isEmpty() && unknown == 0) all.append("§7없음");
        for (Map.Entry<TradeItem, Integer> e : offered.entrySet()) {
            all.append("§e").append(e.getKey().korean).append(" ").append(e.getValue()).append("개  ");
        }
        if (unknown > 0) all.append("§7그 밖의 물건 ").append(unknown).append("개");
        lines.add(all.toString());

        if (Settings.tradeAmount > 0) {
            int have = offered.getOrDefault(Settings.tradeItem, 0);
            String goal = Settings.tradeItem.korean + " " + have + "/" + Settings.tradeAmount;
            lines.add(have >= Settings.tradeAmount
                    ? "§a[맞음] " + goal + " - 확인하고 직접 수락하세요"
                    : "§c[부족] " + goal);
        }
        return lines;
    }

    private void draw(int screenWidth, List<String> lines) {
        int width = 0;
        for (String line : lines) width = Math.max(width, mc.fontRendererObj.getStringWidth(line));
        int left = (screenWidth - width) / 2;
        GlStateManager.disableLighting();
        GlStateManager.disableDepth();
        Gui.drawRect(left - 4, 4, left + width + 4, 8 + lines.size() * 11, 0xC0000000);
        int y = 7;
        for (String line : lines) {
            mc.fontRendererObj.drawStringWithShadow(line, left, y, 0xFFFFFF);
            y += 11;
        }
        GlStateManager.enableDepth();
        GlStateManager.enableLighting();
    }
}
