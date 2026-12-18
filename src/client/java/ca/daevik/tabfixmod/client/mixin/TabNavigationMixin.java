package ca.daevik.tabfixmod.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * In inventory/container screens, slot-group focus navigation (vanilla: hardcoded Tab)
 * is driven by the "List Players" keybind instead.
 *
 * - Default users (List Players = Tab): behaviour is identical to vanilla.
 * - If List Players is on another key: that key does Tab navigation (Shift = backwards),
 *   and raw Tab is ignored by navigation, so Tab can be used as a hotbar-swap key.
 *
 * Client-only. No keybinds, translations or network channels are added.
 */
@Mixin(Screen.class)
public abstract class TabNavigationMixin {
	private static final int TAB = 9;     // SDL keycode for Tab, as used by Screen.keyPressed
	private static final int NONE = -1;   // not a navigation key

	@Redirect(
		method = "keyPressed",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/input/KeyEvent;shortcutKey()I")
	)
	private int tabfixmod$remapNavigationKey(KeyEvent event) {
		int key = event.shortcutKey();
		if (!((Object) this instanceof AbstractContainerScreen<?>)) {
			return key;
		}
		if (Minecraft.getInstance().options.keyPlayerList.matches(event)) {
			return TAB;
		}
		return key == TAB ? NONE : key;
	}
}
