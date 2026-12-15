package com.mypit;

import com.mypit.core.PitChat;
import com.mypit.feature.LobbyWatcher;
import net.minecraft.client.Minecraft;
import net.minecraft.scoreboard.ScoreObjective;

import java.util.Locale;

/** 지금 더 핏 안에 있는지 오른쪽 점수판 제목으로 확인한다. */
public final class PitWorld {
    private static boolean inPit;

    private PitWorld() {}

    public static boolean isInPit() {
        return inPit;
    }

    static void refresh() {
        boolean before = inPit;
        inPit = check(Minecraft.getMinecraft());
        // 더 핏에 막 들어왔을 때 먼저 만들어진 이름표를 다시 만든다.
        if (inPit && !before) LobbyWatcher.refreshNameTags();
    }

    private static boolean check(Minecraft mc) {
        if (mc.theWorld == null || mc.thePlayer == null) return false;
        ScoreObjective sidebar = mc.theWorld.getScoreboard().getObjectiveInDisplaySlot(1);
        if (sidebar == null) return false;
        return PitChat.stripColors(sidebar.getDisplayName()).toUpperCase(Locale.ROOT).contains("PIT");
    }
}
