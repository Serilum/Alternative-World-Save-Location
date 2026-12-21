package com.serilum.alternativeworldsavelocation.mixin;

import com.mojang.datafixers.DataFixer;
import com.serilum.alternativeworldsavelocation.util.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.LevelStorageSource;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.File;

@Mixin(value = Minecraft.class, priority = 1001)
public class MinecraftMixin {
	@Shadow public @Final File gameDirectory;
	@Shadow private @Final DataFixer fixerUpper;
	@Shadow private @Mutable @Final LevelStorageSource levelSource;

	@Inject(method = "getLevelSource()Lnet/minecraft/world/level/storage/LevelStorageSource;", at = @At(value = "HEAD"))
	private void getLevelSource(CallbackInfoReturnable<LevelStorageSource> cir) {
		this.levelSource = Util.getConfiguredLevelSource(this.levelSource, this.gameDirectory.toPath(), this.fixerUpper);
	}

	@Inject(method = "createWorldOpenFlows()Lnet/minecraft/client/gui/screens/worldselection/WorldOpenFlows;", at = @At(value = "HEAD"))
	private void createWorldOpenFlows(CallbackInfoReturnable<WorldOpenFlows> cir) {
		this.levelSource = Util.getConfiguredLevelSource(this.levelSource, this.gameDirectory.toPath(), this.fixerUpper);
	}
}
