package dev.blockexception.bexceptmod;

import java.lang.management.ManagementFactory;
import java.util.ArrayList;
import java.util.List;

import com.sun.management.OperatingSystemMXBean;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.ParticleStatus;

final class BExceptModForgeState {
	private static final OperatingSystemMXBean OS_BEAN =
			ManagementFactory.getPlatformMXBean(OperatingSystemMXBean.class);
	private static final BExceptModForgeConfig CONFIG = BExceptModForgeConfig.load();
	private static boolean gammaEnabled;
	private static double previousGamma;
	private static PerformanceSnapshot performanceSnapshot;

	private BExceptModForgeState() {
	}

	static void initialize() {
		BExceptModTranslations.setLanguage(CONFIG.language);
	}

	static void tick(Minecraft client) {
		while (BExceptModForgeClient.getGammaKeyMapping().consumeClick()) {
			toggleGamma(client);
		}

		double targetGamma = Math.max(previousGamma, CONFIG.nightVisionPercent / 100.0);
		if (gammaEnabled && client.options.gamma().get() != targetGamma) {
			client.options.gamma().set(targetGamma);
		}

		while (BExceptModForgeClient.getPerformanceKeyMapping().consumeClick()) {
			togglePerformanceMode(client);
		}
	}

	static List<String> getHudLines() {
		Minecraft minecraft = Minecraft.getInstance();
		long maxMemory = Runtime.getRuntime().maxMemory();
		long usedMemory = Runtime.getRuntime().totalMemory() - Runtime.getRuntime().freeMemory();
		long freeMemory = maxMemory - usedMemory;

		List<String> lines = new ArrayList<>();
		if (CONFIG.showFps) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.fps") + ": " + minecraft.getFps());
			if (CONFIG.showFrameTime) {
				lines.add(String.format(
						java.util.Locale.ROOT,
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
					+ toMegabytes(usedMemory) + " / " + toMegabytes(freeMemory) + " MB");
		}
		if (performanceSnapshot != null) {
			lines.add(BExceptModTranslations.translate("bexceptmod.hud.performance") + ": "
					+ BExceptModTranslations.translate("bexceptmod.hud.on"));
		}
		return lines;
	}

	static BExceptModForgeConfig getConfig() {
		return CONFIG;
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
		client.options.gamma().set(Math.max(previousGamma, CONFIG.nightVisionPercent / 100.0));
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

	private static String getCpuUsage() {
		if (OS_BEAN == null) {
			return "n/v";
		}

		double load = OS_BEAN.getProcessCpuLoad();
		return load < 0 ? "n/v" : Math.round(load * 100) + "%";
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
