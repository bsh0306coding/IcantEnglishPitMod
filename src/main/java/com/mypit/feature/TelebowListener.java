package com.mypit.feature;

import com.mypit.PitWorld;
import com.mypit.core.Cooldown;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.sound.PlaySoundEvent;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TelebowListener {
    public static final Cooldown COOLDOWN = new Cooldown();
    private final Minecraft mc = Minecraft.getMinecraft();

    @SubscribeEvent
    public void onShoot(ArrowLooseEvent event) {
        if (!PitWorld.isInPit() || mc.thePlayer == null || !mc.thePlayer.isSneaking()) return;
        COOLDOWN.shoot(PitItems.enchantLevel(event.bow, "telebow"), System.currentTimeMillis());
    }

    @SubscribeEvent
    public void onSound(PlaySoundEvent event) {
        if ("random.successful_hit".equals(event.name)) COOLDOWN.arrowHit(System.currentTimeMillis());
    }
}
