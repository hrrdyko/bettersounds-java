package bettersounds.mixin;

import bettersounds.client.CombatSounds;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Mengganti suara serangan pemain (entity.player.attack.*) dengan suara hit sesuai senjata yang dipegang. */
@Mixin(SoundEngine.class)
public abstract class SoundEngineMixin {
	@Inject(method = "play", at = @At("HEAD"), cancellable = true, require = 0)
	private void bettersounds$hit(SoundInstance instance, CallbackInfoReturnable<SoundEngine.PlayResult> cir) {
		bettersounds.client.Diag.engine++;
		try {
			if (CombatSounds.tryReplace(instance)) cir.setReturnValue(SoundEngine.PlayResult.STARTED_SILENTLY);
		} catch (RuntimeException e) {
			bettersounds.client.SoundConfig.LOGGER.warn("Gagal mengganti suara hit", e);
		}
	}
}
