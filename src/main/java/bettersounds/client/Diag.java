package bettersounds.client;

/** Penghitung sederhana untuk mengecek apakah hook suara benar-benar terpanggil di game (/bettersounds test). */
public final class Diag {
	public static volatile int engine, attack, swing, use, select;

	private Diag() {}

	/** Status event suara combat + jumlah pemanggilan tiap hook sejak game dibuka. */
	public static String report() {
		StringBuilder sb = new StringBuilder("[Better Sounds] ");
		for (String e : new String[] {"combat.hit.sword.strong", "item.swing.sword", "item.select.sword"}) {
			sb.append(e).append(bettersounds.ModSounds.get(e) == null ? "=TIDAK ADA " : "=ok ");
		}
		return sb.append("| ").append(summary()).toString();
	}

	public static String summary() {
		return "SoundEngine.play=" + engine + ", attack=" + attack + ", swing=" + swing + ", use=" + use
				+ ", select=" + select;
	}
}
