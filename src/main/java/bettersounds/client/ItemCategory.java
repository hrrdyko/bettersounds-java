package bettersounds.client;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;

/** Mengenali jenis senjata/alat dan bahannya dari id item, untuk memilih suara yang cocok. */
public final class ItemCategory {
	private ItemCategory() {}

	/** Bagian nama item tanpa namespace (mis. "iron_sword"), atau "" kalau kosong. */
	public static String path(ItemStack s) {
		if (s == null || s.isEmpty()) return "";
		String id = String.valueOf(BuiltInRegistries.ITEM.getKey(s.getItem()));
		int c = id.indexOf(':');
		return (c >= 0 ? id.substring(c + 1) : id).toLowerCase(java.util.Locale.ROOT);
	}

	/** Jenis senjata/alat spesifik, atau null kalau bukan senjata/alat yang dikenal. */
	public static String weapon(String p) {
		if (p.isEmpty()) return null;
		if (p.contains("katana")) return "katana";
		if (p.contains("dagger") || p.contains("knife")) return "dagger";
		if (p.contains("scythe")) return "scythe";
		if (p.contains("sickle")) return "sickle";
		if (p.contains("glaive") || p.contains("halberd")) return "glaive";
		if (p.contains("gauntlet")) return "gauntlet";
		if (p.contains("whip")) return "whip";
		if (p.contains("staff") || p.contains("wand")) return "staff";
		if (p.contains("club") || p.contains("hammer")) return "club";
		if (p.equals("mace")) return "mace";
		if (p.equals("trident")) return "trident";
		if (p.contains("spear")) return "spear";
		if (p.endsWith("sword")) return "sword";
		if (p.endsWith("pickaxe")) return "pickaxe";
		if (p.endsWith("axe")) return "axe";
		if (p.endsWith("shovel")) return "shovel";
		if (p.endsWith("hoe")) return "hoe";
		if (p.equals("crossbow")) return "crossbow";
		if (p.equals("bow")) return "bow";
		if (p.endsWith("rod") || p.equals("stick")) return "rods";
		return null;
	}

	/** Bahan alat (wooden, stone, copper, iron, gold, diamond, netherite) atau "general". */
	public static String material(String p) {
		if (p.startsWith("wooden_")) return "wooden";
		if (p.startsWith("stone_")) return "stone";
		if (p.startsWith("copper_")) return "copper";
		if (p.startsWith("iron_")) return "iron";
		if (p.startsWith("golden_") || p.startsWith("gold_")) return "gold";
		if (p.startsWith("diamond_")) return "diamond";
		if (p.startsWith("netherite_")) return "netherite";
		return "general";
	}

	/** Kategori cadangan (armor, shield, block, item) untuk suara pilih item yang tidak punya suara khusus. */
	public static String fallback(ItemStack s) {
		String p = path(s);
		if (p.endsWith("_helmet") || p.endsWith("_chestplate") || p.endsWith("_leggings") || p.endsWith("_boots")
				|| p.equals("elytra")) return "armor";
		if (p.equals("shield")) return "shield";
		if (s != null && s.getItem() instanceof BlockItem) return "block";
		return "item";
	}

	/** Jenis senjata untuk suara hit (sama dengan nama folder suara combat); "general" kalau tidak dikenal. */
	public static String hitWeapon(String p) {
		String w = weapon(p);
		if (w == null) return "general";
		switch (w) {
			case "sword", "axe", "mace", "club", "dagger", "gauntlet", "glaive", "katana", "scythe", "sickle", "staff", "whip":
				return w;
			case "trident", "spear":
				return "spear";
			default:
				return "general";
		}
	}
}
