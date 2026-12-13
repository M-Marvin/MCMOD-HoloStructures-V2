package de.m_marvin.holostruct.client.holograms.rendering;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.CompiledShaderProgram;

public class PostChainExtras {

	private static boolean depthTestOverride = false;
	
	public static boolean isDepthTestOverrideEnabled() {
		return depthTestOverride;
	}
	
	public static void enableDepthTestOverride() {
		depthTestOverride = true;
	}

	public static void disableDepthTestOverride() {
		depthTestOverride = false;
	}
	
	public static void setupExtraUniforms(CompiledShaderProgram shader) {
		
		if (Minecraft.getInstance().level != null) {
			shader.safeGetUniform("TickTime").set((float) (Minecraft.getInstance().level.getGameTime() % 0xFFFF + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true)));
		}
		
	}
	
}
