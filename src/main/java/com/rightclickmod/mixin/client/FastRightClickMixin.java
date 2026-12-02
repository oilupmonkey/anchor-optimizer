package com.rightclickmod.mixin.client;

import com.rightclickmod.config.RightClickConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class FastRightClickMixin {
	@Shadow private int rightClickDelay;
	@Shadow public LocalPlayer player;
	@Shadow public MultiPlayerGameMode gameMode;

	@Inject(method = "tick", at = @At("HEAD"))
	private void rightClickMod$onTick(CallbackInfo ci) {
		RightClickConfig cfg = RightClickConfig.INSTANCE;
		if (!cfg.enableFastRightClick) return;

		Minecraft client = (Minecraft) (Object) this;
		if (this.player == null || this.gameMode == null) return;
		if (client.gui.screen() != null && !cfg.workInScreens) return;

		if (client.options.keyUse.isDown()) {
			int target = Math.max(0, cfg.clickDelayTicks);
			if (this.rightClickDelay > target) {
				this.rightClickDelay = target;
			}
		}
	}
}
