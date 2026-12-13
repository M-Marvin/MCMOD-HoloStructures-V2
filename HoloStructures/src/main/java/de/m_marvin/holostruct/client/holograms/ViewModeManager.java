package de.m_marvin.holostruct.client.holograms;

import java.io.IOException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;

public class ViewModeManager implements ResourceManagerReloadListener{
	
	private final Map<ResourceLocation, ResourceLocation> viewmode2posteffectMap = new LinkedHashMap<ResourceLocation, ResourceLocation>();
	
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
						ResourceLocation postEffectName = ResourceLocation.tryParse(value.getAsString());
						viewmode2posteffectMap.put(viewModeName, postEffectName);
					}
				}
			} catch (JsonSyntaxException | IOException e) {
				throw new RuntimeException("unable to load view mode json", e);
			}
		}
	}
	
	public Collection<ResourceLocation> getViewModes() {
		return this.viewmode2posteffectMap.keySet();
	}
	
	public ResourceLocation getViewModeEffect(ResourceLocation viewMode) {
		return this.viewmode2posteffectMap.get(viewMode);
	}
	
}
