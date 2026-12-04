package dev.blockexception.bexceptmod;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Properties;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.fabricmc.loader.api.FabricLoader;

final class BExceptModConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("bexceptmod");
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("bexceptmod.properties");

	String language = "en_us";
	boolean showFps = true;
	boolean showFrameTime;
	boolean showCpu = true;
	boolean showRam = true;
	int nightVisionPercent = 100;
	int renderDistance = 8;
	int simulationDistance = 5;
	int entityDistancePercent = 50;
	boolean disableClouds = true;
	boolean disableAmbientOcclusion = true;
	boolean disableEntityShadows = true;
	boolean minimalParticles = true;
	boolean reduceExplosionParticle;
	boolean reduceExplosionDebris;
	boolean disableBiomeBlend = true;
	boolean disableMipmaps = true;

	private BExceptModConfig() {
	}

	static BExceptModConfig load() {
		BExceptModConfig config = new BExceptModConfig();
		if (!Files.exists(FILE)) {
			return config;
		}

		Properties properties = new Properties();
		try (InputStream input = Files.newInputStream(FILE)) {
			properties.load(input);
		} catch (IOException | IllegalArgumentException exception) {
			LOGGER.warn("Could not read BExceptMod config at {}, using default settings", FILE, exception);
			return config;
		}

		config.language = BExceptModTranslations.normalizeLanguage(properties.getProperty("language", config.language));
		config.showFps = readBoolean(properties, "showFps", config.showFps);
		config.showFrameTime = readBoolean(properties, "showFrameTime", config.showFrameTime);
		config.showCpu = readBoolean(properties, "showCpu", config.showCpu);
		config.showRam = readBoolean(properties, "showRam", config.showRam);
		config.nightVisionPercent = readInt(properties, "nightVisionPercent", config.nightVisionPercent, 1, 100);
		config.renderDistance = readInt(properties, "renderDistance", config.renderDistance, 2, 32);
		config.simulationDistance = readInt(properties, "simulationDistance", config.simulationDistance, 2, 32);
		config.entityDistancePercent = readInt(properties, "entityDistancePercent", config.entityDistancePercent, 10, 100);
		config.disableClouds = readBoolean(properties, "disableClouds", config.disableClouds);
		config.disableAmbientOcclusion = readBoolean(properties, "disableAmbientOcclusion", config.disableAmbientOcclusion);
		config.disableEntityShadows = readBoolean(properties, "disableEntityShadows", config.disableEntityShadows);
		config.minimalParticles = readBoolean(properties, "minimalParticles", config.minimalParticles);
		boolean reduceExplosionEffects = readBoolean(properties, "reduceExplosionEffects", false);
		config.reduceExplosionParticle = readBoolean(properties, "reduceExplosionParticle", reduceExplosionEffects);
		config.reduceExplosionDebris = readBoolean(properties, "reduceExplosionDebris", reduceExplosionEffects);
		config.disableBiomeBlend = readBoolean(properties, "disableBiomeBlend", config.disableBiomeBlend);
		config.disableMipmaps = readBoolean(properties, "disableMipmaps", config.disableMipmaps);
		return config;
	}

	void save() {
		Properties properties = new Properties();
		properties.setProperty("language", language);
		properties.setProperty("showFps", Boolean.toString(showFps));
		properties.setProperty("showFrameTime", Boolean.toString(showFrameTime));
		properties.setProperty("showCpu", Boolean.toString(showCpu));
		properties.setProperty("showRam", Boolean.toString(showRam));
		properties.setProperty("nightVisionPercent", Integer.toString(nightVisionPercent));
		properties.setProperty("renderDistance", Integer.toString(renderDistance));
		properties.setProperty("simulationDistance", Integer.toString(simulationDistance));
		properties.setProperty("entityDistancePercent", Integer.toString(entityDistancePercent));
		properties.setProperty("disableClouds", Boolean.toString(disableClouds));
		properties.setProperty("disableAmbientOcclusion", Boolean.toString(disableAmbientOcclusion));
		properties.setProperty("disableEntityShadows", Boolean.toString(disableEntityShadows));
		properties.setProperty("minimalParticles", Boolean.toString(minimalParticles));
		properties.setProperty("reduceExplosionParticle", Boolean.toString(reduceExplosionParticle));
		properties.setProperty("reduceExplosionDebris", Boolean.toString(reduceExplosionDebris));
		properties.setProperty("disableBiomeBlend", Boolean.toString(disableBiomeBlend));
		properties.setProperty("disableMipmaps", Boolean.toString(disableMipmaps));

		Path temporaryFile = FILE.resolveSibling(FILE.getFileName() + ".tmp");
		try {
			Files.createDirectories(FILE.getParent());
			try (OutputStream output = Files.newOutputStream(temporaryFile)) {
				properties.store(output, "BExceptMod settings");
			}
			try {
				Files.move(temporaryFile, FILE, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
			} catch (AtomicMoveNotSupportedException exception) {
				Files.move(temporaryFile, FILE, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException exception) {
			LOGGER.error("Could not save BExceptMod config at {}", FILE, exception);
		}
	}

	private static boolean readBoolean(Properties properties, String key, boolean defaultValue) {
		String value = properties.getProperty(key);
		if (value == null) {
			return defaultValue;
		}

		String trimmed = value.trim();
		if (!trimmed.equalsIgnoreCase("true") && !trimmed.equalsIgnoreCase("false")) {
			LOGGER.warn("Invalid boolean value '{}' for BExceptMod config key {}, using {}", value, key, defaultValue);
			return defaultValue;
		}
		return Boolean.parseBoolean(trimmed);
	}

	private static int readInt(Properties properties, String key, int defaultValue, int min, int max) {
		String value = properties.getProperty(key);
		if (value == null) {
			return defaultValue;
		}

		int parsed;
		try {
			parsed = Integer.parseInt(value.trim());
		} catch (NumberFormatException exception) {
			LOGGER.warn("Invalid integer value '{}' for BExceptMod config key {}, using {}", value, key, defaultValue);
			return defaultValue;
		}

		if (parsed < min || parsed > max) {
			int clamped = Math.max(min, Math.min(max, parsed));
			LOGGER.warn("BExceptMod config key {} must be between {} and {} (was {}), using {}", key, min, max, parsed, clamped);
			return clamped;
		}
		return parsed;
	}
}
