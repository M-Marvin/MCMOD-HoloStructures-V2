package de.m_marvin.holostruct.client.mixin;

import org.spongepowered.asm.mixin.Debug;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import de.m_marvin.holostruct.client.holograms.rendering.PostChainExtras;
import net.minecraft.client.renderer.CompiledShaderProgram;
import net.minecraft.client.renderer.PostPass;

@Debug(export = true)
@Mixin(PostPass.class)
public class PostPassExtraUniforms {
	
	@Shadow
    private CompiledShaderProgram shader;
	
	@Inject(
			method = "lambda$addToFrame$1",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/CompiledShaderProgram;safeGetUniform(Ljava/lang/String;)Lcom/mojang/blaze3d/shaders/AbstractUniform;")
	)
	private void inject(CallbackInfo info) {
		PostChainExtras.setupExtraUniforms(this.shader);
	}
	
}
