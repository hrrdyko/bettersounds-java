package bettersounds.mixin;

import bettersounds.client.UiSounds;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Suara item saat slot di layar kontainer (inventory, peti, dst.) diklik. */
@Mixin(MultiPlayerGameMode.class)
public abstract class MultiPlayerGameModeMixin {
	@Inject(method = "handleContainerInput", at = @At("HEAD"), require = 0)
	private void bettersounds$slotClick(int containerId, int slotId, int button, ContainerInput input, Player player,
			CallbackInfo ci) {
		UiSounds.slotClick(player.containerMenu, slotId, input.name());
	}
}
