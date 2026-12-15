package com.mypit.feature;

import com.mypit.PitWorld;
import com.mypit.Settings;
import com.mypit.core.PlayerLists.Kind;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.RenderPlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.UUID;

/** 정한 한 사람과 친구만 보이게 한다. 그 사람이 로비에 없으면 모두 다시 보인다. 게임을 끄면 풀린다. */
public class FocusMode {
    public static String target = "";
    private final Minecraft mc = Minecraft.getMinecraft();

    public static boolean isActive() {
        if (target.isEmpty() || !PitWorld.isInPit()) return false;
        for (String name : LobbyWatcher.players()) {
            if (name.equalsIgnoreCase(target)) return true;
        }
        return false;
    }

    @SubscribeEvent
    public void onRenderPlayer(RenderPlayerEvent.Pre event) {
        if (target.isEmpty() || event.entityPlayer == mc.thePlayer || !isActive()) return;
        String name = event.entityPlayer.getName();
        UUID id = event.entityPlayer.getUniqueID();
        boolean npc = id != null && id.version() == 2;
        if (npc || name.equalsIgnoreCase(target) || Settings.LISTS.has(Kind.FRIEND, name)) return;
        event.setCanceled(true);
    }
}
