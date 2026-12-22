package bettersounds.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

public class BetterSoundsClient implements ClientModInitializer {
	private static boolean openNext = false;
	private static int lastSlot = -1;
	private static boolean fallbackChecked = false;
	private static KeyMapping openKey;

	@Override
	public void onInitializeClient() {
		SoundConfig.migrateOldDefaults();
		SoundConfig startCfg = SoundConfig.load();
		SoundRuntime.rebuild(startCfg);
		try {
			// render ulang hanya kalau ada suara Library yang butuh render tapi hasilnya belum ada
			boolean needRender = false;
			for (String rel : SoundConfig.allMembers()) {
				if (startCfg.needsRender(rel)
						&& !java.nio.file.Files.exists(SoundConfig.RENDER_DIR.resolve(SoundConfig.stem(rel) + ".wav"))) {
					needRender = true;
					break;
				}
			}
			PackBuilder.build(startCfg, needRender); // pack harus sudah ada sebelum resource pertama dimuat
		} catch (Exception e) {
			SoundConfig.LOGGER.error("Gagal membuat pack Better Sounds saat start", e);
		}

		// Keybind (default: K = kode GLFW 75, bisa diubah di Controls)
		KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("bettersounds", "main"));
		openKey = KeyMappingHelper.registerKeyMapping(
				new KeyMapping("key.bettersounds.open", InputConstants.Type.KEYBOARD, 75, category));

		// /bettersounds -> buka layar pengaturan
		ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
				dispatcher.register(LiteralArgumentBuilder.<FabricClientCommandSource>literal("bettersounds")
						.executes(ctx -> {
							openNext = true; // dibuka di tick berikutnya, setelah layar chat tertutup
							return 1;
						})
						// /bettersounds test -> putar suara hit pedang + tampilkan hook mana yang sudah terpanggil
						.then(LiteralArgumentBuilder.<FabricClientCommandSource>literal("test")
								.executes(ctx -> {
									String msg = Diag.report();
									UiSounds.play(bettersounds.ModSounds.get("combat.hit.sword.strong"));
									SoundConfig.LOGGER.info(msg);
									ctx.getSource().sendFeedback(net.minecraft.network.chat.Component.literal(msg));
									return 1;
								}))));

		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			// suara pindah slot hotbar: dicek tiap tick (tanpa mixin)
			if (mc.player == null) {
				lastSlot = -1;
			} else {
				int now = mc.player.getInventory().getSelectedSlot();
				if (lastSlot != -1 && now != lastSlot) {
					Diag.select++;
					UiSounds.hotbar();
					UiSounds.select(mc.player.getMainHandItem());
					UiSounds.itemOwn(mc.player.getMainHandItem());
				}
				lastSlot = now;
			}
			if (!fallbackChecked) {
				fallbackChecked = true;
				// kalau mixin pack tersembunyi tidak aktif, pasang cadangan lewat folder resourcepacks
				if (!HiddenPack.seen) {
					SoundConfig.LOGGER.warn("Mixin pack tidak aktif saat start, memakai pack di folder resourcepacks");
					PackBuilder.fallbackFolderPack(mc);
				}
			}
			while (openKey.consumeClick()) {
				if (mc.gui.screen() == null) openNext = true;
			}
			if (openNext) {
				openNext = false;
				mc.gui.setScreen(new ConfigScreen(mc.gui.screen()));
				releaseMouse(mc);
			}
		});
	}

	/** Memastikan kursor mouse tidak terkunci (lewat refleksi agar tidak bergantung pada nama field). */
	private static void releaseMouse(net.minecraft.client.Minecraft mc) {
		try {
			Object handler = net.minecraft.client.Minecraft.class.getField("mouseHandler").get(mc);
			handler.getClass().getMethod("releaseMouse").invoke(handler);
		} catch (Throwable t) {
			SoundConfig.LOGGER.warn("Tidak bisa melepas kursor mouse", t);
		}
	}
}
