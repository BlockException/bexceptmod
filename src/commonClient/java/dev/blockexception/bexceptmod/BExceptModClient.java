package dev.blockexception.bexceptmod;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import com.sun.management.OperatingSystemMXBean;

import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.CloudStatus;
import net.minecraft.server.level.ParticleStatus;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public class BExceptModClient implements ClientModInitializer {
	private static final OperatingSystemMXBean OS_BEAN =
			ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
	private static final BExceptModConfig CONFIG = BExceptModConfig.load();
	private static boolean gammaEnabled;
	private static double previousGamma;
	private static PerformanceSnapshot performanceSnapshot;

	@Override
	public void onInitializeClient() {
		BExceptModTranslations.setLanguage(CONFIG.language);
		BExceptModClientPlatform.initialize();
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (getGammaKeyMapping().consumeClick()) {
				toggleGamma(client);
			}

			if (gammaEnabled && client.options.gamma().get() != 1.0) {
				client.options.gamma().set(1.0);
			}

			while (getPerformanceKeyMapping().consumeClick()) {
				togglePerformanceMode(client);
			}
		});
		// Restore the player's gamma and graphics settings before the client shuts down,
		// so the temporary values are not written to options.txt.
		ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			if (gammaEnabled) {
				gammaEnabled = false;
				client.options.gamma().set(previousGamma);
			}
			if (performanceSnapshot != null) {
				performanceSnapshot.restore(client);
				performanceSnapshot = null;
			}
		});
	}

	static List<String> getHudLines() {
		Minecraft minecraft = Minecraft.getInstance();
		long maxMemory = Runtime.getRuntime().maxMemory();
		long usedMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();

		List<String> lines = new ArrayList<>();
		if (CONFIG.showFps) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.fps") + ": " + minecraft.getFps());
			if (CONFIG.showFrameTime) {
				lines.add(String.format(
						Locale.ROOT,
						"%s: %.1f ms",
						BExceptModTranslations.translate("bexceptmod.hud.frame_time"),
						minecraft.getFrameTimeNs() / 1_000_000.0
				));
			}
		}
		if (CONFIG.showCpu) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.cpu") + ": " + getCpuUsage());
		}
		if (CONFIG.showRam) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.ram") + ": "
					+ toMegabytes(usedMemory) + " / " + toMegabytes(maxMemory) + " MB");
		}
		if (performanceSnapshot != null) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.performance") + ": "
					+ BExceptModTranslations.translate("bexceptmod.hud.on"));
		}
		return lines;
	}

	private static void togglePerformanceMode(Minecraft client) {
		if (performanceSnapshot != null) {
			performanceSnapshot.restore(client);
			performanceSnapshot = null;
			return;
		}

		performanceSnapshot = PerformanceSnapshot.capture(client);
		applyPerformanceSettings(client);
	}

	private static void toggleGamma(Minecraft client) {
		if (gammaEnabled) {
			gammaEnabled = false;
			client.options.gamma().set(previousGamma);
			return;
		}

		previousGamma = client.options.gamma().get();
		gammaEnabled = true;
		client.options.gamma().set(1.0);
	}

	private static void applyPerformanceSettings(Minecraft client) {
		client.options.renderDistance().set(CONFIG.renderDistance);
		client.options.simulationDistance().set(CONFIG.simulationDistance);
		client.options.entityDistanceScaling().set(CONFIG.entityDistancePercent / 100.0);
		client.options.cloudStatus().set(CONFIG.disableClouds ? CloudStatus.OFF : performanceSnapshot.cloudStatus);
		client.options.ambientOcclusion().set(!CONFIG.disableAmbientOcclusion && performanceSnapshot.ambientOcclusion);
		client.options.entityShadows().set(!CONFIG.disableEntityShadows && performanceSnapshot.entityShadows);
		client.options.particles().set(CONFIG.minimalParticles ? ParticleStatus.MINIMAL : performanceSnapshot.particles);
		client.options.biomeBlendRadius().set(CONFIG.disableBiomeBlend ? 0 : performanceSnapshot.biomeBlendRadius);
		client.options.mipmapLevels().set(CONFIG.disableMipmaps ? 0 : performanceSnapshot.mipmapLevels);
	}

	static void applyConfigSettings() {
		BExceptModTranslations.setLanguage(CONFIG.language);
		if (performanceSnapshot != null) {
			Minecraft client = Minecraft.getInstance();
			performanceSnapshot.restore(client);
			performanceSnapshot = null;
			togglePerformanceMode(client);
		}
	}

	public static boolean isGammaEnabled() {
		return gammaEnabled;
	}

	public static float getNightVisionStrength() {
		return CONFIG.nightVisionPercent / 100.0F;
	}

	public static boolean shouldReduceExplosionParticle() {
		return CONFIG.reduceExplosionParticle;
	}

	public static boolean shouldReduceExplosionDebris() {
		return CONFIG.reduceExplosionDebris;
	}

	static KeyMapping getGammaKeyMapping() {
		return BExceptModClientPlatform.getGammaKeyMapping();
	}

	static KeyMapping getPerformanceKeyMapping() {
		return BExceptModClientPlatform.getPerformanceKeyMapping();
	}

	static BExceptModConfig getConfig() {
		return CONFIG;
	}

	private static String getCpuUsage() {
		if (OS_BEAN == null) {
			return BExceptModTranslations.translate("bexceptmod.hud.unavailable");
		}

		double load = OS_BEAN.getProcessCpuLoad();
		return load < 0
				? BExceptModTranslations.translate("bexceptmod.hud.unavailable")
				: Math.round(load * 100) + "%";
	}

	private static long toMegabytes(long bytes) {
		return bytes / (1024 * 1024);
	}

	private record PerformanceSnapshot(
			int renderDistance,
			int simulationDistance,
			double entityDistanceScaling,
			CloudStatus cloudStatus,
			boolean ambientOcclusion,
			boolean entityShadows,
			ParticleStatus particles,
			int biomeBlendRadius,
			int mipmapLevels
	) {
		private static PerformanceSnapshot capture(Minecraft client) {
			return new PerformanceSnapshot(
					client.options.renderDistance().get(),
					client.options.simulationDistance().get(),
					client.options.entityDistanceScaling().get(),
					client.options.cloudStatus().get(),
					client.options.ambientOcclusion().get(),
					client.options.entityShadows().get(),
					client.options.particles().get(),
					client.options.biomeBlendRadius().get(),
					client.options.mipmapLevels().get()
			);
		}

		private void restore(Minecraft client) {
			client.options.renderDistance().set(renderDistance);
			client.options.simulationDistance().set(simulationDistance);
			client.options.entityDistanceScaling().set(entityDistanceScaling);
			client.options.cloudStatus().set(cloudStatus);
			client.options.ambientOcclusion().set(ambientOcclusion);
			client.options.entityShadows().set(entityShadows);
			client.options.particles().set(particles);
			client.options.biomeBlendRadius().set(biomeBlendRadius);
			client.options.mipmapLevels().set(mipmapLevels);
		}
	}
}
