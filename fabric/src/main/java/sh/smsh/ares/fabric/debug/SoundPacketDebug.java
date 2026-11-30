package sh.smsh.ares.fabric.debug;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityTypes;
import org.jetbrains.annotations.NotNull;
import sh.smsh.ares.disguise.DisguiseBinding;
import sh.smsh.ares.disguise.DisguiseRegistry;
import sh.smsh.ares.fabric.disguise.DisguiseHeads;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class SoundPacketDebug {

    private static boolean enabled;

    public static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    public static void report(@NotNull final Holder<SoundEvent> sound, @NotNull final SoundSource source) {
        if (!enabled) {
            return;
        }

        final LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || !disguisedAsDolphin(player)) {
            return;
        }

        player.sendSystemMessage(Component.literal(
                "[Ares] Sound " + sound.getRegisteredName() + " source " + source.getName()));
    }

    private static boolean disguisedAsDolphin(@NotNull final LocalPlayer player) {
        final DisguiseBinding binding = DisguiseRegistry.getByPlayerName(player.getName().getString());
        if (binding == null) {
            return false;
        }

        return EntityTypes.DOLPHIN.equals(DisguiseHeads.entityTypeForHead(binding.getHeadKey()));
    }
}
