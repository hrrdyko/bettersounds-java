package bettersounds.mixin;

import bettersounds.client.UiSounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TridentItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suara saat mulai mengisi lemparan trident. */
@Mixin(TridentItem.class)
public abstract class TridentItemMixin {
	@Inject(method = "use",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startUsingItem(Lnet/minecraft/world/InteractionHand;)V"),
			require = 0)
	private void bettersounds$charge(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<?> cir) {
		UiSounds.itemUse(player, "item.use.trident_charge");
	}
}
