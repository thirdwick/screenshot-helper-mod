package com.thirdwick.screenshothelper.actions;

import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

public class ScreenshotKeyHandler {
    private final KeyBinding copyScreenshotKey = new KeyBinding("Copy last screenshot", Keyboard.KEY_NONE,
            "Screenshot Helper");
    private final KeyBinding openScreenshotsKey = new KeyBinding("Open screenshots folder", Keyboard.KEY_NONE,
            "Screenshot Helper");

    public ScreenshotKeyHandler() {
        ClientRegistry.registerKeyBinding(copyScreenshotKey);
        ClientRegistry.registerKeyBinding(openScreenshotsKey);
        ScreenshotConfigKeyActions.register();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }
        if (copyScreenshotKey.isPressed()) {
            ScreenshotActions.copyScreenshot(null);
        }
        if (openScreenshotsKey.isPressed()) {
            ScreenshotActions.openScreenshotsFolder();
        }
        if (ScreenshotHelperConfig.copyScreenshotKey != null && ScreenshotHelperConfig.copyScreenshotKey.isActive()) {
            ScreenshotHelperConfig.copyScreenshotKey.run();
        }
        if (ScreenshotHelperConfig.openScreenshotsKey != null && ScreenshotHelperConfig.openScreenshotsKey.isActive()) {
            ScreenshotHelperConfig.openScreenshotsKey.run();
        }
    }
}
