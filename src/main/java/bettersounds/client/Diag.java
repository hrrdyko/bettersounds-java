package bettersounds.client;

/** Penghitung sederhana untuk mengecek apakah hook suara benar-benar terpanggil di game (/bettersounds test). */
public final class Diag {
	public static volatile int engine, attack, swing, use, select;

	private Diag() {}

	public static String summary() {
		return "SoundEngine.play=" + engine + ", attack=" + attack + ", swing=" + swing + ", use=" + use
				+ ", select=" + select;
	}
}
