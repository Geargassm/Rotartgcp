package fr.iglee42.evolvedmekanism.mixins.client;

import fr.iglee42.evolvedmekanism.client.ClientSwingTracker;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public class LocalPlayerSwingMixin {

    @Inject(method = "swing(Lnet/minecraft/world/InteractionHand;)V", at = @At("RETURN"))
    private void evolvedmekanism$recordLocalSwing(InteractionHand hand, CallbackInfo ci) {
        if (!ClientSwingTracker.isApplyingServerSwing()) {
            ClientSwingTracker.recordLocalSwing(hand);
        }
    }
}
