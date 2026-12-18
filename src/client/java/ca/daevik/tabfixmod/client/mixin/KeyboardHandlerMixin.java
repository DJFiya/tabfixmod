package ca.daevik.tabfixmod.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.navigation.FocusNavigationEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.KeyEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Routes keys for inventory/container screens before the screen (or anything patched
 * into it) sees them:
 * - List Players key, when it isn't Tab: slot-group navigation (Shift = backwards).
 * - Tab bound to a hotbar slot: hover-swap into that slot, no navigation.
 * - Raw Tab otherwise (when List Players isn't Tab): ignored.
 * Default setups (List Players = Tab) fall through to vanilla untouched.
 */
@Mixin(KeyboardHandler.class)
public abstract class KeyboardHandlerMixin {
	@Unique private static final int TAB = 9; // SDL keycode for Tab (KeyEvent.shortcutKey)
	@Unique private static final Logger LOGGER = LoggerFactory.getLogger("tabfixmod");

	@WrapOperation(
		method = "keyPress",
		at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;keyPressed(Lnet/minecraft/client/input/KeyEvent;)Z")
	)
	private boolean tabfixmod$routeInventoryKeys(Screen screen, KeyEvent event, Operation<Boolean> original) {
		if (!(screen instanceof AbstractContainerScreen<?> container) || tabfixmod$isTyping(screen)) {
			return original.call(screen, event);
		}
		Options options = Minecraft.getInstance().options;
		boolean isTab = event.shortcutKey() == TAB;

		if (options.keyPlayerList.matches(event)) {
			if (isTab) {
				return original.call(screen, event); // default setup: vanilla behaviour
			}
			LOGGER.info("[TabFix] List Players key -> slot navigation");
			tabfixmod$navigate(screen, !event.hasShiftDown());
			return true;
		}

		if (isTab) {
			for (KeyMapping hotbar : options.keyHotbarSlots) {
				if (hotbar.matches(event)) {
					LOGGER.info("[TabFix] Tab -> hotbar swap");
					((AbstractContainerScreenAccessor) container).tabfixmod$checkHotbarKeyPressed(event);
					return true;
				}
			}
			LOGGER.info("[TabFix] Tab ignored");
			return true;
		}

		return original.call(screen, event);
	}

	@Unique
	private static void tabfixmod$navigate(Screen screen, boolean forward) {
		FocusNavigationEvent.TabNavigation nav = new FocusNavigationEvent.TabNavigation(forward);
		ComponentPath path = screen.nextFocusPath(nav);
		if (path == null) {
			screen.clearFocus();
			path = screen.nextFocusPath(nav);
		}
		if (path != null) {
			((ScreenAccessor) screen).tabfixmod$changeFocus(path);
		}
	}

	/** True when a text box (search, rename, etc.) has focus, so keys must go to it. */
	@Unique
	private static boolean tabfixmod$isTyping(Screen screen) {
		GuiEventListener focused = screen.getFocused();
		while (focused != null) {
			if (focused instanceof EditBox box) {
				return box.canConsumeInput();
			}
			focused = focused instanceof ContainerEventHandler parent ? parent.getFocused() : null;
		}
		return false;
	}
}
