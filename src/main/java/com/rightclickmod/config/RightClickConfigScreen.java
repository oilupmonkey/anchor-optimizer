package com.rightclickmod.config;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class RightClickConfigScreen extends Screen {
	private final Screen parent;
	private Button enabledButton;
	private Button delayButton;
	private Button screensButton;

	public RightClickConfigScreen(Screen parent) {
		super(Component.literal("RightClickMod Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		int centerX = this.width / 2;
		int startY = this.height / 4 + 8;
		int w = 220;
		int h = 20;

		enabledButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
			RightClickConfig.INSTANCE.enableFastRightClick = !RightClickConfig.INSTANCE.enableFastRightClick;
			RightClickConfig.save();
			refreshLabels();
		}).bounds(centerX - w / 2, startY, w, h).build());

		// Click delay button cycles from 1 to 10 ticks.
		delayButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
			int next = RightClickConfig.INSTANCE.clickDelayTicks + 1;
			if (next > 10) next = 1;
			RightClickConfig.INSTANCE.clickDelayTicks = next;
			RightClickConfig.save();
			refreshLabels();
		}).bounds(centerX - w / 2, startY + 24, w, h).build());

		screensButton = addRenderableWidget(Button.builder(Component.empty(), b -> {
			RightClickConfig.INSTANCE.workInScreens = !RightClickConfig.INSTANCE.workInScreens;
			RightClickConfig.save();
			refreshLabels();
		}).bounds(centerX - w / 2, startY + 48, w, h).build());

		addRenderableWidget(Button.builder(Component.literal("Reset Defaults"), b -> {
			RightClickConfig.resetDefaults();
			RightClickConfig.save();
			refreshLabels();
		}).bounds(centerX - w / 2, startY + 80, w, h).build());

		addRenderableWidget(Button.builder(Component.literal("Done"), b -> onClose())
				.bounds(centerX - w / 2, startY + 104, w, h).build());

		refreshLabels();
	}

	private void refreshLabels() {
		RightClickConfig c = RightClickConfig.INSTANCE;

		Component enabledState = Component.literal(c.enableFastRightClick ? "ON" : "OFF")
				.withStyle(c.enableFastRightClick ? ChatFormatting.GREEN : ChatFormatting.RED);
		enabledButton.setMessage(Component.literal("Fast Right Click: ").append(enabledState));

		int delay = c.clickDelayTicks;
		float cps = 20.0f / delay;
		delayButton.setMessage(Component.literal(String.format(
				"Click Delay: %d tick%s (%.1f clicks/sec)", delay, delay == 1 ? "" : "s", cps)));

		Component screenState = Component.literal(c.workInScreens ? "ENABLED" : "DISABLED")
				.withStyle(c.workInScreens ? ChatFormatting.GREEN : ChatFormatting.RED);
		screensButton.setMessage(Component.literal("Work In GUIs: ").append(screenState));
	}

	@Override
	public void onClose() {
		RightClickConfig.save();
		this.minecraft.gui.setScreen(this.parent);
	}
}
