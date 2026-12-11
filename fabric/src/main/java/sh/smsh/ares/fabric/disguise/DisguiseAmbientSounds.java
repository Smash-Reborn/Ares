package sh.smsh.ares.fabric.disguise;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.animal.chicken.ChickenSoundVariant;
import net.minecraft.world.entity.animal.cow.CowSoundVariant;
import net.minecraft.world.entity.animal.pig.PigSoundVariant;
import net.minecraft.world.entity.animal.wolf.WolfSoundVariant;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import sh.smsh.ares.config.ModSettingsConfig.AmbientDisguiseKit;
import sh.smsh.ares.disguise.DisguiseBinding;
import sh.smsh.ares.disguise.DisguiseRegistry;
import sh.smsh.ares.feature.impl.DisableAmbientDisguiseSoundsFeature;
import sh.smsh.ares.settings.ModSettings;

import java.util.HashSet;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class DisguiseAmbientSounds {

    /** Step and shared ambient sounds are played on the disguise. The same id farther away stays audible. */
    private static final double CANCEL_DISTANCE = 2.0D;
    private static final double CANCEL_DISTANCE_SQR = CANCEL_DISTANCE * CANCEL_DISTANCE;

    private static final Map<AmbientDisguiseKit, Set<Identifier>> DISGUISE_SOUNDS = Map.ofEntries(
            Map.entry(AmbientDisguiseKit.SKELETON, step(SoundEvents.SKELETON_STEP)),
            Map.entry(AmbientDisguiseKit.IRON_GOLEM, step(SoundEvents.IRON_GOLEM_STEP)),
            Map.entry(AmbientDisguiseKit.SPIDER, step(SoundEvents.SPIDER_STEP)),
            Map.entry(AmbientDisguiseKit.WOLF, wolfSteps(SoundEvents.WOLF_SOUNDS)),
            Map.entry(AmbientDisguiseKit.WITHER_SKELETON, step(SoundEvents.WITHER_SKELETON_STEP)),
            Map.entry(AmbientDisguiseKit.ZOMBIE, step(SoundEvents.ZOMBIE_STEP)),
            Map.entry(AmbientDisguiseKit.COW, cowSteps(SoundEvents.COW_SOUNDS)),
            Map.entry(AmbientDisguiseKit.PIG, pigSteps(SoundEvents.PIG_SOUNDS)),
            Map.entry(AmbientDisguiseKit.CHICKEN, chickenSteps(SoundEvents.CHICKEN_SOUNDS)),
            Map.entry(AmbientDisguiseKit.SHEEP, step(SoundEvents.SHEEP_STEP)),
            Map.entry(AmbientDisguiseKit.GOAT, step(SoundEvents.GOAT_STEP)),
            Map.entry(AmbientDisguiseKit.MOOSHROOM, cowSteps(SoundEvents.COW_SOUNDS)),
            Map.entry(AmbientDisguiseKit.POLAR_BEAR, step(SoundEvents.POLAR_BEAR_STEP)),
            Map.entry(AmbientDisguiseKit.DROWNED, step(SoundEvents.DROWNED_STEP)),
            Map.entry(AmbientDisguiseKit.DOLPHIN, step(SoundEvents.DOLPHIN_SWIM))
    );

    public static boolean shouldCancel(@NotNull final SoundInstance sound) {
        if (!DisableAmbientDisguiseSoundsFeature.shouldApply()) {
            return false;
        }

        final double x;
        final double y;
        final double z;

        if (sound.isRelative()) {
            final Entity listener = listener();
            if (listener == null) {
                return false;
            }
            x = listener.getX() + sound.getX();
            y = listener.getY() + sound.getY();
            z = listener.getZ() + sound.getZ();
        } else {
            x = sound.getX();
            y = sound.getY();
            z = sound.getZ();
        }

        final Identifier soundId = sound.getIdentifier();
        for (final Map.Entry<AmbientDisguiseKit, Set<Identifier>> entry : DISGUISE_SOUNDS.entrySet()) {
            if (!entry.getValue().contains(soundId) || !ModSettings.isAmbientDisguiseKitEnabled(entry.getKey())) {
                continue;
            }

            if (nearDisguise(entityType(entry.getKey()), x, y, z)) {
                return true;
            }
        }

        return false;
    }

    @NotNull
    public static Identifier headTexture(@NotNull final AmbientDisguiseKit kit) {
        return DisguiseHeads.textureFor(entityType(kit));
    }

    @NotNull
    private static EntityType<?> entityType(@NotNull final AmbientDisguiseKit kit) {
        return switch (kit) {
            case SKELETON -> EntityTypes.SKELETON;
            case IRON_GOLEM -> EntityTypes.IRON_GOLEM;
            case SPIDER -> EntityTypes.SPIDER;
            case WOLF -> EntityTypes.WOLF;
            case WITHER_SKELETON -> EntityTypes.WITHER_SKELETON;
            case ZOMBIE -> EntityTypes.ZOMBIE;
            case COW -> EntityTypes.COW;
            case PIG -> EntityTypes.PIG;
            case CHICKEN -> EntityTypes.CHICKEN;
            case SHEEP -> EntityTypes.SHEEP;
            case GOAT -> EntityTypes.GOAT;
            case MOOSHROOM -> EntityTypes.MOOSHROOM;
            case POLAR_BEAR -> EntityTypes.POLAR_BEAR;
            case DROWNED -> EntityTypes.DROWNED;
            case DOLPHIN -> EntityTypes.DOLPHIN;
        };
    }

    @Nullable
    private static Entity listener() {
        final Minecraft minecraft = Minecraft.getInstance();
        final Entity camera = minecraft.getCameraEntity();
        return camera != null ? camera : minecraft.player;
    }

    private static boolean nearDisguise(@NotNull final EntityType<?> type, final double x, final double y, final double z) {
        final Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return false;
        }

        for (final DisguiseBinding binding : DisguiseRegistry.getAll()) {
            if (!type.equals(DisguiseHeads.entityTypeForHead(binding.getHeadKey()))) {
                continue;
            }

            Entity disguise = minecraft.level.getEntity(binding.getEntityId());
            if (disguise == null && binding.isSelfInferred()) {
                disguise = minecraft.player;
            }
            if (disguise != null && disguise.distanceToSqr(x, y, z) <= CANCEL_DISTANCE_SQR) {
                return true;
            }
        }

        return false;
    }

    @NotNull
    private static Set<Identifier> step(@NotNull final SoundEvent sound) {
        return Set.of(sound.location());
    }

    /**
     * Each cow sound set has its own step sound, such as {@code entity.cow.step} and {@code entity.cow_moody.step}.
     */
    @NotNull
    private static Set<Identifier> cowSteps(@NotNull final Map<?, CowSoundVariant> sounds) {
        final Set<Identifier> steps = new HashSet<>();
        for (final CowSoundVariant variant : sounds.values()) {
            add(steps, variant.stepSound());
        }
        return Set.copyOf(steps);
    }

    /**
     * Adult variants share one step sound. The baby set has its own.
     */
    @NotNull
    private static Set<Identifier> pigSteps(@NotNull final Map<?, PigSoundVariant> sounds) {
        final Set<Identifier> steps = new HashSet<>();
        for (final PigSoundVariant variant : sounds.values()) {
            add(steps, variant.adultSounds().stepSound());
            add(steps, variant.babySounds().stepSound());
        }
        return Set.copyOf(steps);
    }

    @NotNull
    private static Set<Identifier> chickenSteps(@NotNull final Map<?, ChickenSoundVariant> sounds) {
        final Set<Identifier> steps = new HashSet<>();
        for (final ChickenSoundVariant variant : sounds.values()) {
            add(steps, variant.adultSounds().stepSound());
            add(steps, variant.babySounds().stepSound());
        }
        return Set.copyOf(steps);
    }

    @NotNull
    private static Set<Identifier> wolfSteps(@NotNull final Map<?, WolfSoundVariant> sounds) {
        final Set<Identifier> steps = new HashSet<>();
        for (final WolfSoundVariant variant : sounds.values()) {
            add(steps, variant.adultSounds().stepSound());
            add(steps, variant.babySounds().stepSound());
        }
        return Set.copyOf(steps);
    }

    private static void add(@NotNull final Set<Identifier> steps, @NotNull final Optional<Holder<SoundEvent>> sound) {
        sound.ifPresent(holder -> steps.add(holder.value().location()));
    }
}
