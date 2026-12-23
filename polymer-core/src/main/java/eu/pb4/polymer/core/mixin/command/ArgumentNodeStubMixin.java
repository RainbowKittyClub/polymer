package eu.pb4.polymer.core.mixin.command;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import eu.pb4.polymer.core.impl.networking.TransformingPacketCodec;
import net.minecraft.commands.suggestions.AskServer;
import net.minecraft.commands.suggestions.SerializableCustomSuggestion;
import net.minecraft.commands.suggestions.SuggestSummonableEntities;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net/minecraft/network/protocol/game/ClientboundCommandsPacket$ArgumentNodeStubWithSuggestion")
public class ArgumentNodeStubMixin {
    // A vanilla client only knows about client-side entity types, so leave summon suggestions to the server.
    @ModifyExpressionValue(method = "<clinit>", at = @At(value = "FIELD", target = "Lnet/minecraft/commands/suggestions/SerializableSuggestionTypes;STREAM_CODEC:Lnet/minecraft/network/codec/StreamCodec;"), require = 1)
    private static StreamCodec<RegistryFriendlyByteBuf, SerializableCustomSuggestion> polymer$askServerForSummonSuggestions(
            StreamCodec<RegistryFriendlyByteBuf, SerializableCustomSuggestion> codec) {
        return TransformingPacketCodec.encodeOnly(codec,
                (buf, suggestion) -> suggestion instanceof SuggestSummonableEntities ? AskServer.INSTANCE : suggestion);
    }
}
