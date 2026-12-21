package com.serilum.alternativeworldsavelocation.util;

import com.mojang.datafixers.DataFixer;
import com.natamus.collective.functions.ConfigFunctions;
import com.serilum.alternativeworldsavelocation.data.Variables;
import net.minecraft.world.level.storage.LevelStorageSource;

import java.io.File;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.regex.Matcher;

public class Util {
	public static String returnSystemSpecificPath(String path) {
		return path.replace("\\\\", "\\").replaceAll("(\\\\+|/+)", Matcher.quoteReplacement(File.separator));
	}

	public static LevelStorageSource getConfiguredLevelSource(LevelStorageSource levelSource, Path gameDirectory, DataFixer fixerUpper) {
		HashMap<String, String> configValues = ConfigFunctions.getConfigValues(Reference.MOD_ID);
		boolean changeSaveLocation = configValues.getOrDefault("changeDefaultWorldSaveLocation", "false").equals("true");
		if (!changeSaveLocation && levelSource != Variables.configuredLevelSource) {
			return levelSource;
		}

		try {
			Path savesPath = gameDirectory.resolve("saves");
			Path backupsPath = gameDirectory.resolve("backups");
			if (changeSaveLocation) {
				String savesLocation = returnSystemSpecificPath(configValues.getOrDefault("defaultMinecraftWorldSaveLocation", "").strip());
				savesPath = Paths.get(savesLocation);
				backupsPath = Paths.get(savesLocation + File.separator + "_Backups");

				if (configValues.getOrDefault("changeDefaultWorldBackupLocation", "false").equals("true")) {
					backupsPath = Paths.get(returnSystemSpecificPath(configValues.getOrDefault("defaultMinecraftWorldBackupLocation", "").strip()));
				}
			}

			if (isSamePath(levelSource.getBaseDir(), savesPath) && isSamePath(levelSource.getBackupPath(), backupsPath)) {
				return levelSource;
			}

			Variables.configuredLevelSource = new LevelStorageSource(savesPath, backupsPath, LevelStorageSource.parseValidator(gameDirectory.resolve("allowed_symlinks.txt")), fixerUpper);
			return Variables.configuredLevelSource;
		}
		catch (Exception ignored) {
			return levelSource;
		}
	}

	public static boolean isSamePath(Path path, Path otherPath) {
		return path.toAbsolutePath().normalize().equals(otherPath.toAbsolutePath().normalize());
	}
}
