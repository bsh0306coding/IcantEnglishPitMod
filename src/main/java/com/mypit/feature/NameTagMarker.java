package com.mypit.feature;

import com.mypit.PitWorld;
import com.mypit.Settings;
import com.mypit.core.PlayerLists.Kind;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** 머리 위 이름 뒤에 표시를 붙인다. 이름표가 보이는 범위는 바꾸지 않는다. */
public class NameTagMarker {
    @SubscribeEvent
    public void onName(PlayerEvent.NameFormat event) {
        if (!Settings.nameTagMark || !PitWorld.isInPit()) return;
        String mark = "";
        if (Settings.LISTS.has(Kind.FRIEND, event.username)) mark = " \u00A7a[친구]";
        else if (Settings.LISTS.has(Kind.ENEMY, event.username)) mark = " \u00A7c[적]";
        if (LobbyWatcher.isNicked(event.entityPlayer.getUniqueID())) mark += " \u00A79[닉]";
        event.displayname = event.displayname + mark;
    }
}
