package eu.pb4.polymer.soundpatcher.impl;

import eu.pb4.polymer.common.impl.CompatStatus;
import eu.pb4.polymer.core.api.block.PolymerBlockUtils;
import eu.pb4.polymer.core.api.item.PolymerBlockItemStandIns;
import eu.pb4.polymer.core.api.utils.PolymerUtils;
import eu.pb4.polymer.resourcepack.api.PolymerResourcePackUtils;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

import java.util.Optional;

public class CoreBridge {
    // True while polymer-core fixed the entity a sound leaves out from the client's own prediction.
    public static boolean isSoundExclusionFinal() {
        return CompatStatus.POLYMER_CORE && PolymerUtils.isPlaySoundExclusionFinal();
    }

    // 26.4 can silence an entire block sound set at registry sync, even without a pack.
    private static boolean isSilenced(BlockState state) {
        return !SoundPatchImpl.FORCE_DISABLE && (SoundPatchImpl.VANILLA_BLOCK_SOUNDS || state.getSounds()
                .map(key -> SoundRemapperImpl.SILENCED_BLOCK_SOUNDS.contains(key.identifier())).orElse(false));
    }

    // A converted sound reaches a client with the pack only from the server, so it never plays its own.
    public static void registerMutedPlaceSounds() {
        PolymerBlockItemStandIns.registerMutedBlockSounds(CoreBridge::isSilenced);
        PolymerBlockItemStandIns.registerMutedSound((sound, context) ->
                SoundRemapperImpl.isConverted(sound) && PolymerResourcePackUtils.hasMainPack(context));
    }

    // True when this player's client mutes its own copy of the sound, so it hears only the server's.
    public static boolean isMutedFor(SoundEvent sound, Entity entity) {
        return CompatStatus.POLYMER_CORE && entity instanceof ServerPlayer player
                && PolymerBlockItemStandIns.isMuted(sound, player.connection.getPacketContext());
    }

    public static Optional<Holder<BlockSoundSet>> getClientSideSoundGroup(BlockState state, Level level, @Nullable Entity entity) {
        if (CompatStatus.POLYMER_CORE && entity instanceof ServerPlayer player) {
            state = PolymerBlockUtils.getPolymerBlockState(state, player.connection.getPacketContext());
        }

        return state.getSoundsAsHolder(level);
    }

    public static Optional<Holder<BlockSoundSet>> getClientSideSoundGroupBreaking(BlockState state, Level level, @Nullable Entity entity) {
        if (CompatStatus.POLYMER_CORE && entity instanceof ServerPlayer player) {
            var context = player.connection.getPacketContext();
            state = PolymerBlockUtils.getPolymerBlockState(PolymerBlockUtils.getBreakEventBlockState(state, context), context);
        }

        return state.getSoundsAsHolder(level);
    }
}
