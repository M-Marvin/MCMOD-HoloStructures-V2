package de.m_marvin.holostruct.client.event;

import de.m_marvin.holostruct.client.mixin.GameWindowResizeDetection;
import net.neoforged.bus.api.Event;

/**
 * Custom Mixin event for window resize detection
 * Fired from the {@link GameWindowResizeDetection} mixin.
 * @author M_Marvin
 */
public class GameWindowResizeEvent extends Event {
	
	private final int width;
	private final int height;
	
	public GameWindowResizeEvent(int width, int height) {
		this.width = width;
		this.height = height;
	}
	
	public int getWidth() {
		return width;
	}
	
	public int getHeight() {
		return height;
	}
	
}
