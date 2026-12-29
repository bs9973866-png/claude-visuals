package dev.cinder.pvp;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.sound.SoundEvent;
import net.minecraft.util.Identifier;

public final class Sounds {
    private Sounds() {}

    public static void play(String name, float volume) {
        SoundEvent event = SoundEvent.of(Identifier.of("cinder", name));
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(event, 1f, volume));
    }
}
