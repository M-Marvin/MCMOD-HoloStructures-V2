package de.m_marvin.holostruct.client.holograms.rendering.posteffect;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.resource.CrossFrameResourcePool;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.resource.ResourceHandle;

import de.m_marvin.holostruct.HoloStruct;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class PostChainHandler implements ResourceManagerReloadListener {

	private static boolean depthTestOverride = false;
	
	public static boolean isDepthTestOverrideEnabled() {
		return depthTestOverride;
	}

	private final Map<ResourceLocation, ResourceLocation> viewmode2posteffectMap = new LinkedHashMap<ResourceLocation, ResourceLocation>();
	
	private PostChain activePostChain;
	private ResourceLocation activePostEffect;
	private Set<ResourceLocation> lastSetTargets;
	
	private final CrossFrameResourcePool resourcePool = new CrossFrameResourcePool(3);
	private FrameGraphBuilder frameGraph;
	private Map<ResourceLocation, ResourceHandle<RenderTarget>> targets = new HashMap<>();
	
	@Override
	public void onResourceManagerReload(ResourceManager resourceManager) {
		viewmode2posteffectMap.clear();
		for (var resource : resourceManager.listResources("view_mode", loc -> loc.getPath().endsWith(".json")).values()) {
			try {
				JsonElement json = JsonParser.parseReader(resource.openAsReader());
				if (json.isJsonObject()) {
					for (var key : json.getAsJsonObject().keySet()) {
						JsonElement value = json.getAsJsonObject().get(key);
						if (!value.isJsonPrimitive())
							continue;
						ResourceLocation viewModeName = ResourceLocation.tryParse(key);
						ResourceLocation postEffectName = value.getAsString().isBlank() ? null : ResourceLocation.tryParse(value.getAsString());
						viewmode2posteffectMap.put(viewModeName, postEffectName);
					}
				}
			} catch (JsonSyntaxException | IOException e) {
				throw new RuntimeException("unable to load view mode json", e);
			}
		}
		
		// auto reload post effect after resource reload, prevents the old instance from spaming GL errors
		if (this.activePostEffect != null && this.lastSetTargets != null) {
			setPostChain(this.activePostEffect, this.lastSetTargets);
		}
	}
	
	public Collection<ResourceLocation> getViewModes() {
		return this.viewmode2posteffectMap.keySet();
	}
	
	public ResourceLocation getViewModeEffect(ResourceLocation viewMode) {
		return this.viewmode2posteffectMap.get(viewMode);
	}
	
	public boolean setViewMode(ResourceLocation viewMode, Set<ResourceLocation> targets) {
		return setPostChain(getViewModeEffect(viewMode), targets);
	}
	
	public boolean setPostChain(ResourceLocation postEffect, Set<ResourceLocation> targets) {
		if (this.activePostChain != null)
			this.activePostChain = null;
		if (this.activePostEffect != null)
			this.activePostEffect = null;
		
		if (postEffect == null)
			return true;

		try {
			this.activePostChain = Minecraft.getInstance().getShaderManager().getPostChain(postEffect, targets);
			this.activePostEffect = postEffect;
			this.lastSetTargets = targets;
			return true;
		} catch (JsonSyntaxException e) {
			HoloStruct.LOGGER.warn("Failed to parse holographic post effect: {}", postEffect, e);
			return false;
		}
	}
	
	public boolean hasPostChain() {
		return this.activePostChain != null;
	}
	
	public PostChain getPostChain() {
		return activePostChain;
	}
	
	public void registerTarget(ResourceLocation name, RenderTargetDescriptor descriptor) {
		this.targets.put(name, this.frameGraph.createInternal(name.getPath(), descriptor));
	}

	public void registerExternalTarget(ResourceLocation name, RenderTarget target) {
		this.targets.put(name, this.frameGraph.importExternal(name.getPath(), target));
	}
	
	public RenderTarget getTarget(ResourceLocation name) {
		if (this.targets.containsKey(name)) {
			return this.targets.get(name).get();
		}
		return null;
	}
	
	public void prepareForFrame() {
		this.targets.clear();
		this.frameGraph = new FrameGraphBuilder();
	}
	
	public void applyToFrame(RenderTarget target) {
		// Enable PostChainSelectiveInjection
		depthTestOverride = true;
		
		MapTargetBundle targets = new MapTargetBundle();
		for (var entry : this.targets.entrySet()) {
			targets.addTarget(entry.getKey(), entry.getValue());
		}
		
		this.activePostChain.addToFrame(this.frameGraph, target.width, target.height, targets);
		this.frameGraph.execute(this.resourcePool);
		
		// Disable PostChainSelectiveInjection
		depthTestOverride = false;
	}
	
}
