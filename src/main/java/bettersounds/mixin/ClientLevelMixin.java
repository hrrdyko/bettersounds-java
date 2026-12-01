package bettersounds.mixin;

import bettersounds.client.CombatSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Menukar suara serangan pemain dengan suara hit khusus senjata (lihat CombatSounds). */
@Mixin(ClientLevel.class)
public abstract class ClientLevelMixin {
	@Unique
	private boolean bettersounds$busy = false;

	@Inject(method = "playSeededSound", at = @At("HEAD"), cancellable = true, require = 0)
	private void bettersounds$replaceHit(Entity source, double x, double y, double z, Holder<SoundEvent> sound,
			SoundSource category, float volume, float pitch, long seed, CallbackInfo ci) {
		if (bettersounds$busy) return;
		ClientLevel self = (ClientLevel) (Object) this;
		SoundEvent rep = CombatSounds.replacement(self, sound.value(), x, y, z);
		if (rep == null) return;
		bettersounds$busy = true;
		try {
			self.playSeededSound(source, x, y, z, Holder.direct(rep), category, volume, pitch, seed);
		} finally {
			bettersounds$busy = false;
		}
		ci.cancel();
	}
}
