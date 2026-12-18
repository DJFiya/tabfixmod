package ca.daevik.tabfixmod.client.mixin;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(Screen.class)
public interface ScreenAccessor {
	@Invoker("changeFocus")
	void tabfixmod$changeFocus(ComponentPath path);
}
