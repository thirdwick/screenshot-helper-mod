package com.thirdwick.screenshothelper;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import cc.polyfrost.oneconfig.utils.commands.CommandManager;
import com.thirdwick.screenshothelper.actions.ScreenshotKeyHandler;
import com.thirdwick.screenshothelper.command.ShotsCommand;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

@Mod(modid = ScreenshotHelperMod.MOD_ID, name = ScreenshotHelperMod.NAME, version = ScreenshotHelperMod.VERSION, clientSideOnly = true, acceptedMinecraftVersions = "[1.8.9]", acceptableRemoteVersions = "*")
public class ScreenshotHelperMod {
    public static final String MOD_ID = "tarotscreenshothelper";
    public static final String NAME = "Screenshot Helper";
    public static final String VERSION = "@VER@";

    public static ScreenshotHelperConfig config;

    @Mod.EventHandler
    public void onInitialize(FMLInitializationEvent event) {
        config = new ScreenshotHelperConfig();
        CommandManager.INSTANCE.registerCommand(new ShotsCommand());
        new ScreenshotKeyHandler();
    }
}
