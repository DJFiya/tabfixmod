# TabFix

Client-side Fabric mod for Minecraft 26.4.x (works on Lunar Client's Fabric profile).

Minecraft 26.4 added keyboard navigation to inventory screens, with **Tab** hardcoded to jump between slot groups. That breaks setups where Tab is bound to a hotbar slot: pressing Tab moves focus instead of swapping the hovered item.

TabFix makes inventory slot-group navigation use your **List Players** keybind instead of hardcoded Tab.

- List Players still on Tab (default): no change from vanilla.
- List Players on another key: that key navigates slot groups (Shift = backwards), and Tab is free to act as a hotbar key.
- Only affects inventory/container screens. Adds no keybinds, translations or network channels.

## Build

Requires JDK 25.

```
./gradlew build
```

The mod jar is `build/libs/tabfixmod-<version>.jar`.

## How it works

One mixin (`TabNavigationMixin`) redirects the `KeyEvent.shortcutKey()` call in `Screen.keyPressed`, which is where vanilla decides whether a key is Tab/arrow navigation, but only when the screen is an `AbstractContainerScreen`.
