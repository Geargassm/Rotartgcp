package fr.iglee42.evolvedmekanism.mixins.client;

import fr.iglee42.evolvedmekanism.client.ClientSwingTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ClientPacketListener.class)
public class ClientPacketListenerMixin {

    @Shadow
    @Final
    private Minecraft minecraft;

    @Redirect(
          method = "handleAnimate",
          at = @At(
                value = "INVOKE",
                target = "Lnet/minecraft/world/entity/LivingEntity;swing(Lnet/minecraft/world/InteractionHand;)V"
          )
    )
    private void evolvedmekanism$deduplicateLocalBlockSwing(LivingEntity entity, InteractionHand hand) {
        if (entity != minecraft.player) {
            entity.swing(hand);
            return;
        }

        if (ClientSwingTracker.consumeServerEcho(hand)) {
            return;
        }

        ClientSwingTracker.beginServerSwing();
        try {
            entity.swing(hand);
        } finally {
            ClientSwingTracker.endServerSwing();
        }
    }
}
