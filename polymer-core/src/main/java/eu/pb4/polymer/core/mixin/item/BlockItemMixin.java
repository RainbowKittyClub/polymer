package eu.pb4.polymer.core.mixin.item;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import eu.pb4.polymer.core.impl.other.ClientBlockClick;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.InteractionResult;

@Mixin(BlockItem.class)
public abstract class BlockItemMixin {
    // The 26.4 sound is optional. Track the placement even if the block has no place sound.
    @Inject(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
    private void polymer$trackPlacement(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir, @Local BlockPos pos) {
        if (ClientBlockClick.current() != null) {
            ClientBlockClick.markPlaced(pos);
        }
    }

    // The place sound leaves the placer out exactly when their client played that same sound itself (one that sounded
    // different, from a stand-in unlike the real block, reaches the placer too); no lift may change that.
    @WrapOperation(method = "place(Lnet/minecraft/world/item/context/BlockPlaceContext;)Lnet/minecraft/world/InteractionResult;", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Holder;Lnet/minecraft/sounds/SoundSource;FF)V"))
    private void polymer$followClientPlaceSound(Level level, Entity source, BlockPos pos, Holder<SoundEvent> sound, SoundSource category, float volume, float pitch, Operation<Void> original, @Local(argsOnly = true) BlockPlaceContext context) {
        var click = ClientBlockClick.current();
        if (click == null) {
            original.call(level, source, pos, sound, category, volume, pitch);
            return;
        }
        try (var ignored = ClientBlockClick.finalExclusion()) {
            original.call(level, click.heardOwnSound(sound.value()) ? context.getPlayer() : null, pos, sound, category, volume, pitch);
        }
    }
}
