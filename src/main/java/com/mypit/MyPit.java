package com.mypit;

import com.mypit.core.Stats;
import com.mypit.feature.ChatListener;
import com.mypit.feature.FocusMode;
import com.mypit.feature.LobbyWatcher;
import com.mypit.feature.NameTagMarker;
import com.mypit.feature.TelebowListener;
import com.mypit.feature.TradeChecker;
import com.mypit.gui.OpenCommand;
import com.mypit.gui.SettingsScreen;
import com.mypit.hud.HudManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.client.ClientCommandHandler;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.world.WorldEvent;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

@Mod(modid = "mypit", name = "MyPit", version = "0.2.0", clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]")
public class MyPit {
    private static final int SAVE_EVERY_TICKS = 1200;

    public static final Stats STATS = new Stats();
    /** 명령어로 설정 창을 열 때, 채팅 창이 닫힌 다음에 열기 위한 표시. */
    public static boolean openSettings;

    private final Minecraft mc = Minecraft.getMinecraft();
    private KeyBinding settingsKey;
    private int ticks;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        Settings.init(event.getModConfigurationDirectory());
    }

    @Mod.EventHandler
    public void init(FMLInitializationEvent event) {
        HudManager.createAll();
        Settings.load();

        settingsKey = new KeyBinding("MyPit 설정 열기", Keyboard.KEY_RSHIFT, "MyPit");
        ClientRegistry.registerKeyBinding(settingsKey);
        ClientCommandHandler.instance.registerCommand(new OpenCommand());

        MinecraftForge.EVENT_BUS.register(this);
        MinecraftForge.EVENT_BUS.register(new HudManager());
        MinecraftForge.EVENT_BUS.register(new ChatListener());
        MinecraftForge.EVENT_BUS.register(new TelebowListener());
        MinecraftForge.EVENT_BUS.register(new TradeChecker());
        MinecraftForge.EVENT_BUS.register(new LobbyWatcher());
        MinecraftForge.EVENT_BUS.register(new NameTagMarker());
        MinecraftForge.EVENT_BUS.register(new FocusMode());
        Runtime.getRuntime().addShutdownHook(new Thread(Settings::save));
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent event) {
        if (settingsKey.isPressed()) mc.displayGuiScreen(new SettingsScreen());
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (openSettings) {
            openSettings = false;
            mc.displayGuiScreen(new SettingsScreen());
        }
        ticks++;
        if (ticks % 20 == 0) PitWorld.refresh();
        if (ticks % SAVE_EVERY_TICKS == 0 && STATS.dirty) Settings.save();
    }

    @SubscribeEvent
    public void onWorldLoad(WorldEvent.Load event) {
        STATS.leaveLobby();
        TelebowListener.COOLDOWN.clear();
        LobbyWatcher.joinLobby();
    }
}
