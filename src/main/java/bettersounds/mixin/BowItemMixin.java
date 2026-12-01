package bettersounds.mixin;

import bettersounds.client.UiSounds;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suara saat mulai menarik busur. */
@Mixin(BowItem.class)
public abstract class BowItemMixin {
	@Inject(method = "use",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/player/Player;startUsingItem(Lnet/minecraft/world/InteractionHand;)V"),
			require = 0)
	private void bettersounds$pull(Level level, Player player, InteractionHand hand, CallbackInfoReturnable<?> cir) {
		UiSounds.itemUse(player, "item.use.bow_charge");
	}
}
