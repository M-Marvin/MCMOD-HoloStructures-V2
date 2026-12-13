package de.m_marvin.holostruct.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import de.m_marvin.holostruct.client.event.GameWindowResizeEvent;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Mixin for the custom {@link GameWindowResizeEvent} event
 * @author M_Marvin
 */
@Mixin(Minecraft.class)
public class GameWindowResizeDetection {
	
	@Inject(at = @At("RETURN"), method = "resizeDisplay()V")
	private static void inject(CallbackInfo info) {
		NeoForge.EVENT_BUS.post(new GameWindowResizeEvent(
				Minecraft.getInstance().getWindow().getWidth(), 
				Minecraft.getInstance().getWindow().getHeight()
		));
	}
	
}
