package fr.iglee42.evolvedmekanism.mixins.compat;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Pseudo
@Mixin(targets = "net.p3pp3rf1y.sophisticatedbackpacks.backpack.BackpackItem", remap = false)
public class SophisticatedBackpackItemMixin {

    @Inject(method = "m_7203_", at = @At("RETURN"), cancellable = true)
    private void evolvedmekanism$consumeBackpackOpen(Level level, Player player, InteractionHand hand,
          CallbackInfoReturnable<InteractionResultHolder<ItemStack>> cir) {
        InteractionResultHolder<ItemStack> result = cir.getReturnValue();
        if (result.getResult().consumesAction()) {
            cir.setReturnValue(level.isClientSide()
                  ? InteractionResultHolder.success(result.getObject())
                  : InteractionResultHolder.consume(result.getObject()));
        }
    }
}
