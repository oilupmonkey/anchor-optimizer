package com.rightclickmod.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class RightClickConfig {
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final File CONFIG_FILE =
			new File(FabricLoader.getInstance().getConfigDir().toFile(), "rightclickmod.json");

	public static final RightClickConfig INSTANCE = new RightClickConfig();

	public boolean enableFastRightClick = true;
	public int clickDelayTicks = 1;
	public boolean workInScreens = false;

	public static void load() {
		if (!CONFIG_FILE.exists()) {
			save();
			return;
		}
		try (FileReader reader = new FileReader(CONFIG_FILE)) {
			JsonObject json = GSON.fromJson(reader, JsonObject.class);
			if (json == null) return;
			INSTANCE.enableFastRightClick = getBool(json, "enableFastRightClick", true);
			INSTANCE.clickDelayTicks = clamp(getInt(json, "clickDelayTicks", 1), 1, 10);
			INSTANCE.workInScreens = getBool(json, "workInScreens", false);
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	public static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("enableFastRightClick", INSTANCE.enableFastRightClick);
		json.addProperty("clickDelayTicks", INSTANCE.clickDelayTicks);
		json.addProperty("workInScreens", INSTANCE.workInScreens);
		try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
			GSON.toJson(json, writer);
		} catch (IOException e) {
			e.printStackTrace();
		}
	}

	public static void resetDefaults() {
		INSTANCE.enableFastRightClick = true;
		INSTANCE.clickDelayTicks = 1;
		INSTANCE.workInScreens = false;
	}

	private static boolean getBool(JsonObject json, String key, boolean def) {
		return json.has(key) ? json.get(key).getAsBoolean() : def;
	}

	private static int getInt(JsonObject json, String key, int def) {
		return json.has(key) ? json.get(key).getAsInt() : def;
	}

	private static int clamp(int value, int min, int max) {
		return Math.max(min, Math.min(max, value));
	}
}
