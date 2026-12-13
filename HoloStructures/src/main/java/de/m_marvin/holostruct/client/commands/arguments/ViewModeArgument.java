package de.m_marvin.holostruct.client.commands.arguments;

import java.util.Arrays;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;

import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;

import de.m_marvin.holostruct.HoloStruct;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.resources.ResourceLocation;

/**
 * Argument for an view mode name
 * @author M_Marvin
 */
public class ViewModeArgument extends ResourceLocationArgument {
	
	private static final Collection<String> EXAMPLES = Arrays.asList("vanilla");
	
	public static ViewModeArgument viewmode() {
		return new ViewModeArgument();
	}
	
	public static ResourceLocation getViewMode(final CommandContext<?> context, final String name) {
		return context.getArgument(name, ResourceLocation.class);
	}
	
	@Override
	public int hashCode() {
		 return 0;
	}
	
	@Override
	public <S> CompletableFuture<Suggestions> listSuggestions(CommandContext<S> p_118250_, SuggestionsBuilder builder) {
		if (!(p_118250_.getSource() instanceof SharedSuggestionProvider)) {
			return Suggestions.empty();
		} else {
			return SharedSuggestionProvider.suggest(
				HoloStruct.CLIENT.HOLORENDERER.getPostEffectHandler().getViewModes().stream().map(ResourceLocation::toString),
				builder
			);
		}
	}
	
	@Override
	public Collection<String> getExamples() {
		 return EXAMPLES;
	}
	
}
