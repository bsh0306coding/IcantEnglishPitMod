package com.mypit.feature;

import com.mypit.MyPit;
import com.mypit.PitWorld;
import com.mypit.Settings;
import com.mypit.core.PitChat;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** 채팅을 읽기만 한다. 채팅을 보내거나 지우지 않는다. */
public class ChatListener {
    private static final byte ACTION_BAR = 2;
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent event) {
        if (event.type == ACTION_BAR || mc.thePlayer == null || !PitWorld.isInPit()) return;
        PitChat chat = PitChat.parse(event.message.getUnformattedText());
        MyPit.STATS.accept(chat, System.currentTimeMillis());

        if (chat.type == PitChat.Type.DEATH) {
            TelebowListener.COOLDOWN.clear();
        } else if (chat.type == PitChat.Type.PLAYER_REMOVED) {
            LobbyWatcher.removalNotice();
        } else if (chat.type == PitChat.Type.TRADE_REQUEST) {
            if (Settings.tradeSound) mc.thePlayer.playSound("random.orb", 1.0F, 1.0F);
        } else if (Settings.mentionSound && chat.mentions(mc.thePlayer.getName())) {
            mc.thePlayer.playSound("random.orb", 1.0F, 1.6F);
        }
    }
}
