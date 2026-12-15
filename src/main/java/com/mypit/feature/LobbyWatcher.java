package com.mypit.feature;

import com.mypit.PitWorld;
import com.mypit.Settings;
import com.mypit.core.BanWatcher;
import com.mypit.core.PlayerLists;
import com.mypit.core.PlayerLists.Kind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.network.NetworkPlayerInfo;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/** Tab 목록에 있는 이름만 본다. 거리, 체력, 장비는 읽지 않고 밖으로 보내지도 않는다. */
public class LobbyWatcher {
    private static final int EVERY_TICKS = 5;
    private static final BanWatcher BANS = new BanWatcher();
    private static final Set<String> ALERTED = new HashSet<>();

    private static List<String> players = Collections.emptyList();
    private static List<String> friends = Collections.emptyList();
    private static List<String> enemies = Collections.emptyList();
    private static List<String> nicked = Collections.emptyList();

    private final Minecraft mc = Minecraft.getMinecraft();
    private int ticks;

    public static List<String> players() { return players; }
    public static List<String> friends() { return friends; }
    public static List<String> enemies() { return enemies; }
    public static List<String> nicked() { return nicked; }

    public static void joinLobby() {
        BANS.joinLobby(System.currentTimeMillis());
        ALERTED.clear();
        players = friends = enemies = nicked = Collections.emptyList();
    }

    static void removalNotice() {
        BANS.notice(System.currentTimeMillis());
    }

    /** 닉네임을 쓰는 사람은 서버가 다른 종류의 번호(UUID 1)를 붙인다. 진짜 이름은 찾지 않는다. */
    static boolean isNicked(UUID id) {
        return id != null && id.version() == 1;
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END || ++ticks % EVERY_TICKS != 0) return;
        if (mc.thePlayer == null || mc.theWorld == null || mc.getNetHandler() == null || !PitWorld.isInPit()) return;

        String me = mc.thePlayer.getName();
        List<String> all = new ArrayList<>();
        List<String> f = new ArrayList<>();
        List<String> e = new ArrayList<>();
        List<String> n = new ArrayList<>();
        for (NetworkPlayerInfo info : mc.getNetHandler().getPlayerInfoMap()) {
            if (info == null || info.getGameProfile() == null) continue;
            String name = info.getGameProfile().getName();
            if (!PlayerLists.isValidName(name)) continue;
            all.add(name);
            if (name.equals(me)) continue;
            if (Settings.LISTS.has(Kind.FRIEND, name)) f.add(name);
            if (Settings.LISTS.has(Kind.ENEMY, name)) e.add(name);
            if (isNicked(info.getGameProfile().getId())) n.add(name);
        }
        Collections.sort(n);
        players = all;
        friends = f;
        enemies = e;
        nicked = n;

        for (String enemy : e) {
            if (ALERTED.add(enemy) && Settings.enemyAlert) {
                say("\u00A7c적 목록의 " + enemy + " 님이 이 로비에 있습니다.");
                mc.thePlayer.playSound("random.orb", 1.0F, 0.6F);
            }
        }

        List<String> banned = BANS.update(all, System.currentTimeMillis());
        if (banned == null || !Settings.banNotice) return;
        if (banned.isEmpty()) say("\u00A77누가 정지됐는지 찾지 못했습니다.");
        else if (banned.size() == 1) say("\u00A7c" + banned.get(0) + " \u00A7f님이 정지된 것 같습니다. \u00A77(추정)");
        else say("\u00A7f정지됐을 수 있는 사람: \u00A7e" + String.join(", ", banned) + " \u00A77(추정)");
    }

    /** 친구나 적을 바꾼 뒤 이름표를 새로 고친다. */
    public static void refreshNameTags() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.theWorld == null) return;
        for (EntityPlayer player : mc.theWorld.playerEntities) player.refreshDisplayName();
    }

    /** 내 화면에만 보이는 글. 서버로 보내지 않는다. */
    private void say(String text) {
        mc.thePlayer.addChatMessage(new ChatComponentText("\u00A76[MyPit] " + text));
    }
}
