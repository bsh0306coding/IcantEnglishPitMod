package com.mypit.hud;

import com.mypit.MyPit;
import com.mypit.PitWorld;
import com.mypit.core.Format;
import com.mypit.core.Stats;
import com.mypit.feature.EventSchedule;
import com.mypit.feature.FocusMode;
import com.mypit.feature.LobbyWatcher;
import com.mypit.feature.PitItems;
import com.mypit.feature.TelebowListener;
import com.mypit.gui.MoveScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.resources.I18n;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.MathHelper;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

public class HudManager {
    public static final List<Hud> ALL = new ArrayList<>();
    private static final int LOW_LIVES = 5;
    private static final int MAX_NAMES = 8;
    private static final String[] COMPASS = {"남", "남서", "서", "북서", "북", "북동", "동", "남동"};
    private static final Deque<Long> CLICKS = new ArrayDeque<>();
    private static final Minecraft mc = Minecraft.getMinecraft();

    public static void createAll() {
        ALL.add(new TextHud("streak", "연속 킬", true, 0.01F, 0.05F, HudManager::streak));
        ALL.add(new TextHud("session", "이번 판 기록", true, 0.01F, 0.14F, HudManager::session));
        ALL.add(new TextHud("mystic", "미스틱 드롭", true, 0.01F, 0.34F, HudManager::mystic));
        ALL.add(new TextHud("events", "다음 이벤트", true, 0.01F, 0.48F, HudManager::events));
        ALL.add(new TextHud("telebow", "텔레보우 시간", true, 0.45F, 0.65F, HudManager::telebow));
        ALL.add(new TextHud("lives", "수명 낮은 미스틱", true, 0.42F, 0.05F, HudManager::lowLives));
        ALL.add(new TextHud("friends", "친구 목록", true, 0.80F, 0.05F,
                p -> names("\u00A7a\u00A7l친구", "\u00A7f", LobbyWatcher.friends(), p)));
        ALL.add(new TextHud("enemies", "적 목록", true, 0.80F, 0.20F,
                p -> names("\u00A7c\u00A7l적", "\u00A7f", LobbyWatcher.enemies(), p)));
        ALL.add(new TextHud("nicked", "닉네임 쓴 사람", true, 0.80F, 0.35F,
                p -> names("\u00A79\u00A7l닉네임 사용", "\u00A77", LobbyWatcher.nicked(), p)));
        ALL.add(new TextHud("venom", "베놈 시간", true, 0.45F, 0.69F, HudManager::venom));
        ALL.add(new TextHud("focus", "한 사람만 보기", true, 0.42F, 0.12F, HudManager::focus));
        ALL.add(new TextHud("players", "로비 인원", true, 0.01F, 0.01F, HudManager::players));
        ALL.add(new TextHud("potion", "내 포션 효과", false, 0.01F, 0.70F, HudManager::potions));
        ALL.add(new ArmorHud(0.93F, 0.55F));
        ALL.add(new TextHud("coords", "좌표", false, 0.01F, 0.90F, HudManager::coords));
        ALL.add(new TextHud("perf", "CPS / FPS", false, 0.01F, 0.94F, HudManager::clicksAndFps));
    }

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.type != RenderGameOverlayEvent.ElementType.TEXT) return;
        if (mc.thePlayer == null || mc.theWorld == null) return;
        if (mc.currentScreen instanceof MoveScreen || mc.gameSettings.showDebugInfo) return;
        ScaledResolution screen = new ScaledResolution(mc);
        for (Hud hud : ALL) {
            if (!hud.enabled || (hud.onlyInPit && !PitWorld.isInPit())) continue;
            hud.render(screen.getScaledWidth(), screen.getScaledHeight(), false);
        }
    }

    @SubscribeEvent
    public void onMouse(MouseEvent event) {
        if (event.button == 0 && event.buttonstate) CLICKS.addLast(System.currentTimeMillis());
    }

    private static List<String> streak(boolean preview) {
        Stats s = MyPit.STATS;
        return Arrays.asList(
                "§c§l연속 킬 §f" + (preview ? 12 : s.streak),
                "§7최고 " + (preview ? 25 : s.bestStreak));
    }

    private static List<String> session(boolean preview) {
        Stats s = MyPit.STATS;
        long now = System.currentTimeMillis();
        return Arrays.asList(
                "§6§l이번 판 기록 §7" + Format.duration(s.elapsed(now)),
                "§f킬 §a" + s.kills + " §f어시 §a" + s.assists + " §f데스 §c" + s.deaths
                        + " §fK/D §e" + Format.decimal(s.killsPerDeath()),
                "§fXP §b" + Format.number(s.xp) + " §7(시간당 " + Format.number(s.perHour(s.xp, now)) + ")",
                "§f골드 §6" + Format.number(s.gold) + " §7(시간당 " + Format.number(s.perHour(s.gold, now)) + ")");
    }

    private static List<String> mystic(boolean preview) {
        Stats s = MyPit.STATS;
        return Arrays.asList(
                "§d§l미스틱 §f" + s.mysticDrops + "개",
                "§f마지막 드롭 뒤 §e" + s.killsSinceMystic + "킬",
                "§f평균 §e" + (s.mysticDrops == 0 ? "-" : Format.decimal(s.killsPerMystic())) + "§f킬마다 1개");
    }

    private static List<String> events(boolean preview) {
        long now = System.currentTimeMillis();
        List<String> lines = new ArrayList<>();
        lines.add("§6§l다음 이벤트");
        for (EventSchedule.Entry e : EventSchedule.upcoming(5, now)) {
            lines.add((e.major ? "§d" : "§e") + Format.eventName(e.name) + " §f" + Format.duration(e.time - now));
        }
        if (lines.size() == 1) {
            lines.add(EventSchedule.hasFailed() ? "§c일정을 받지 못했어요" : "§7불러오는 중...");
        }
        return lines;
    }

    private static List<String> telebow(boolean preview) {
        long left = preview ? 14500 : TelebowListener.COOLDOWN.remaining(System.currentTimeMillis());
        if (left <= 0) return Collections.emptyList();
        return Collections.singletonList("§6텔레보우 §c" + Format.decimal(left / 1000.0) + "초");
    }

    /** 로비에 아무도 없으면 칸을 숨긴다. 8명까지만 적는다. */
    private static List<String> names(String header, String color, List<String> found, boolean preview) {
        List<String> people = found.isEmpty() && preview ? Arrays.asList("Player1", "Player2") : found;
        if (people.isEmpty()) return Collections.emptyList();
        List<String> lines = new ArrayList<>();
        lines.add(header + " \u00A77" + people.size() + "명");
        for (String name : people.subList(0, Math.min(MAX_NAMES, people.size()))) lines.add(color + name);
        if (people.size() > MAX_NAMES) lines.add("\u00A78외 " + (people.size() - MAX_NAMES) + "명");
        return lines;
    }

    /** 베놈에 걸리면 생기는 내 독 효과가 남은 시간. */
    private static List<String> venom(boolean preview) {
        PotionEffect poison = mc.thePlayer.getActivePotionEffect(Potion.poison);
        if (poison == null && !preview) return Collections.emptyList();
        double seconds = poison == null ? 12.0 : poison.getDuration() / 20.0;
        return Collections.singletonList("\u00A75베놈 \u00A7c" + Format.decimal(seconds) + "초");
    }

    private static List<String> focus(boolean preview) {
        if (!preview && FocusMode.target.isEmpty()) return Collections.emptyList();
        String name = FocusMode.target.isEmpty() ? "Player1" : FocusMode.target;
        boolean waiting = !preview && !FocusMode.isActive();
        return Collections.singletonList("\u00A7b한 사람만 보기: \u00A7f" + name + (waiting ? " \u00A77(로비에 없음, 모두 보임)" : ""));
    }

    private static List<String> players(boolean preview) {
        return Collections.singletonList("\u00A7f로비 인원 \u00A7a" + LobbyWatcher.players().size() + "명");
    }

    private static List<String> lowLives(boolean preview) {
        if (preview) return Collections.singletonList("§c§l수명 주의 §f검 이름 §c3");
        List<String> lines = new ArrayList<>();
        addLowLives(lines, mc.thePlayer.inventory.armorInventory);
        addLowLives(lines, mc.thePlayer.inventory.mainInventory);
        return lines;
    }

    private static void addLowLives(List<String> lines, ItemStack[] stacks) {
        for (ItemStack stack : stacks) {
            int lives = PitItems.lives(stack);
            if (lives < 0 || lives > LOW_LIVES || lines.size() >= 4) continue;
            lines.add("§c§l수명 주의 §r" + stack.getDisplayName() + " §c" + lives);
        }
    }

    private static List<String> potions(boolean preview) {
        List<String> lines = new ArrayList<>();
        for (PotionEffect effect : mc.thePlayer.getActivePotionEffects()) {
            Potion potion = Potion.potionTypes[effect.getPotionID()];
            if (potion == null) continue;
            lines.add("§f" + I18n.format(potion.getName()) + " " + (effect.getAmplifier() + 1)
                    + " §7" + Potion.getDurationString(effect));
        }
        if (lines.isEmpty() && preview) lines.add("§f신속 2 §71:30");
        return lines;
    }

    private static List<String> coords(boolean preview) {
        int facing = MathHelper.floor_double(MathHelper.wrapAngleTo180_double(mc.thePlayer.rotationYaw) / 45.0D + 0.5D) & 7;
        return Collections.singletonList("§f" + MathHelper.floor_double(mc.thePlayer.posX)
                + " " + MathHelper.floor_double(mc.thePlayer.posY)
                + " " + MathHelper.floor_double(mc.thePlayer.posZ) + " §7" + COMPASS[facing]);
    }

    private static List<String> clicksAndFps(boolean preview) {
        long oldest = System.currentTimeMillis() - 1000L;
        while (!CLICKS.isEmpty() && CLICKS.peekFirst() < oldest) CLICKS.removeFirst();
        return Collections.singletonList("§f" + CLICKS.size() + " §7CPS  §f" + Minecraft.getDebugFPS() + " §7FPS");
    }
}
