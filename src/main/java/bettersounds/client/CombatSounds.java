package bettersounds.client;

import bettersounds.ModSounds;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;

import java.util.List;

/** Mengganti suara serangan pemain vanilla dengan suara hit sesuai senjata yang dipegang penyerang. */
public final class CombatSounds {
	private static final String PREFIX = "minecraft:entity.player.attack.";

	private CombatSounds() {}

	/** @return event pengganti, atau null kalau suara ini tidak perlu diganti. */
	public static SoundEvent replacement(ClientLevel level, SoundEvent original, double x, double y, double z) {
		String id = original.location().toString();
		if (!id.startsWith(PREFIX)) return null;
		String type = id.substring(PREFIX.length());
		if (!(type.equals("crit") || type.equals("knockback") || type.equals("strong") || type.equals("sweep")
				|| type.equals("weak"))) return null;

		Player attacker = nearestPlayer(level, x, y, z);
		if (attacker == null) return null;
		String weapon = ItemCategory.hitWeapon(ItemCategory.path(attacker.getMainHandItem()));
		SoundEvent ev = ModSounds.get("combat.hit." + weapon + "." + type);
		if (ev == null) ev = ModSounds.get("combat.hit.general." + type);
		return ev;
	}

	/** Suara serangan diputar di posisi penyerang, jadi penyerang = pemain terdekat dari titik suara. */
	private static Player nearestPlayer(ClientLevel level, double x, double y, double z) {
		List<Entity> list = level.getEntities((Entity) null, new AABB(x - 2, y - 2, z - 2, x + 2, y + 3, z + 2));
		Player best = null;
		double bestD = Double.MAX_VALUE;
		for (Entity e : list) {
			if (!(e instanceof Player p)) continue;
			double d = p.distanceToSqr(x, y, z);
			if (d < bestD) {
				bestD = d;
				best = p;
			}
		}
		return best;
	}
}
