package bettersounds.mixin;

import bettersounds.client.UiSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Suara ayunan senjata/alat dan suara mulai menarik busur / mengisi trident (hanya pemain lokal). */
@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {
	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z",
			at = @At("HEAD"), require = 0)
	private void bettersounds$swing(InteractionHand hand, SwingAnimation animation, boolean sendToSwingingEntity,
			CallbackInfoReturnable<Boolean> cir) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!(self instanceof Player player) || !self.level().isClientSide()) return;
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || player != mc.player || hand != InteractionHand.MAIN_HAND || self.isUsingItem()) return;
		// menambang atau memasang blok juga mengayun tangan; itu bukan serangan
		if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) return;
		bettersounds.client.Diag.swing++;
		UiSounds.swing();
	}

	@Inject(method = "startUsingItem", at = @At("HEAD"), require = 0)
	private void bettersounds$use(InteractionHand hand, CallbackInfo ci) {
		LivingEntity self = (LivingEntity) (Object) this;
		if (!(self instanceof Player player) || !self.level().isClientSide()) return;
		bettersounds.client.Diag.use++;
		UiSounds.itemUse(player, self.getItemInHand(hand));
	}
}
