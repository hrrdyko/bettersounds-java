package bettersounds.client;

import bettersounds.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;

/** Mengganti suara serangan pemain vanilla dengan suara hit sesuai senjata yang dipegang pemain lokal. */
public final class CombatSounds {
	private static final String PREFIX = "minecraft:entity.player.attack.";

	private CombatSounds() {}

	/** @return true kalau suara asli sudah digantikan (jangan diputar lagi). */
	public static boolean tryReplace(SoundInstance inst) {
		Minecraft mc = Minecraft.getInstance();
		if (mc == null || mc.player == null) return false;
		String id = inst.getIdentifier().toString();
		if (!id.startsWith(PREFIX)) return false;
		String type = id.substring(PREFIX.length());
		if (!(type.equals("crit") || type.equals("knockback") || type.equals("strong") || type.equals("sweep")
				|| type.equals("weak"))) return false;

		// hanya serangan pemain sendiri: suara serangan diputar di posisi penyerang
		double dx = inst.getX() - mc.player.getX();
		double dy = inst.getY() - mc.player.getY();
		double dz = inst.getZ() - mc.player.getZ();
		if (dx * dx + dy * dy + dz * dz > 16.0) return false;

		String weapon = ItemCategory.hitWeapon(ItemCategory.path(mc.player.getMainHandItem()));
		SoundEvent ev = ModSounds.get("combat.hit." + weapon + "." + type);
		if (ev == null) ev = ModSounds.get("combat.hit.general." + type);
		if (ev == null) {
			SoundConfig.LOGGER.warn("[hit] tidak ada event untuk {} {}", weapon, type);
			return false;
		}
		SoundConfig.LOGGER.info("[hit] {} ({}) -> {}", id, weapon, ev.location());
		UiSounds.play(ev, inst.getPitch(), inst.getVolume());
		return true;
	}
}
