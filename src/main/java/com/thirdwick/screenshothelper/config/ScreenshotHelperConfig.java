package com.thirdwick.screenshothelper.config;

import cc.polyfrost.oneconfig.config.Config;
import cc.polyfrost.oneconfig.config.annotations.Button;
import cc.polyfrost.oneconfig.config.annotations.Dropdown;
import cc.polyfrost.oneconfig.config.annotations.KeyBind;
import cc.polyfrost.oneconfig.config.annotations.Switch;
import cc.polyfrost.oneconfig.config.annotations.Text;
import cc.polyfrost.oneconfig.config.core.OneKeyBind;
import cc.polyfrost.oneconfig.config.data.Mod;
import cc.polyfrost.oneconfig.config.data.ModType;
import com.thirdwick.screenshothelper.ScreenshotHelperMod;
import com.thirdwick.screenshothelper.actions.ScreenshotActions;

public class ScreenshotHelperConfig extends Config {
    @Text(name = "Name template", category = "Auto-Naming", subcategory = "Template")
    public static String nameTemplate = "{server}_{date}_{time}";

    @Dropdown(name = "Server name style", category = "Auto-Naming", subcategory = "Server", options = {
            "Server list name", "Short address", "Full address" })
    public static int serverNameStyle = 0;

    @Dropdown(name = "Date format", category = "Auto-Naming", subcategory = "Date and time", options = { "yyyy-MM-dd",
            "dd-MM-yyyy", "MM-dd-yyyy" })
    public static int dateFormat = 0;

    @Dropdown(name = "Time format", category = "Auto-Naming", subcategory = "Date and time", options = {
            "24-hour (15-45-12)", "12-hour (03-45-12PM)" })
    public static int timeFormat = 1;

    @Switch(name = "Use custom screenshot message", category = "Screenshot Message", subcategory = "Message")
    public static boolean useCustomScreenshotMessage = true;

    @Switch(name = "Show OPEN", category = "Screenshot Message", subcategory = "Buttons")
    public static boolean showOpenButton = true;

    @Switch(name = "Show COPY", category = "Screenshot Message", subcategory = "Buttons")
    public static boolean showCopyButton = true;

    @Switch(name = "Show LOCATION", category = "Screenshot Message", subcategory = "Buttons")
    public static boolean showLocationButton = true;

    @Switch(name = "Show DELETE", category = "Screenshot Message", subcategory = "Buttons")
    public static boolean showDeleteButton = true;

    @Switch(name = "Confirm before deleting", category = "Screenshot Message", subcategory = "Delete")
    public static boolean confirmBeforeDelete = true;

    @Switch(name = "Show file name in message", category = "Screenshot Message", subcategory = "Message")
    public static boolean showFileNameInMessage = false;

    @Dropdown(name = "Message text color", category = "Screenshot Message", subcategory = "Colors", options = { "Black",
            "Dark Blue", "Dark Green", "Dark Aqua", "Dark Red", "Dark Purple", "Gold", "Gray", "Dark Gray", "Blue",
            "Green", "Aqua", "Red", "Light Purple", "Yellow", "White" })
    public static int messageTextColor = 10;

    @Dropdown(name = "OPEN color", category = "Screenshot Message", subcategory = "Colors", options = { "Black",
            "Dark Blue", "Dark Green", "Dark Aqua", "Dark Red", "Dark Purple", "Gold", "Gray", "Dark Gray", "Blue",
            "Green", "Aqua", "Red", "Light Purple", "Yellow", "White" })
    public static int openButtonColor = 11;

    @Dropdown(name = "COPY color", category = "Screenshot Message", subcategory = "Colors", options = { "Black",
            "Dark Blue", "Dark Green", "Dark Aqua", "Dark Red", "Dark Purple", "Gold", "Gray", "Dark Gray", "Blue",
            "Green", "Aqua", "Red", "Light Purple", "Yellow", "White" })
    public static int copyButtonColor = 13;

    @Dropdown(name = "LOCATION color", category = "Screenshot Message", subcategory = "Colors", options = { "Black",
            "Dark Blue", "Dark Green", "Dark Aqua", "Dark Red", "Dark Purple", "Gold", "Gray", "Dark Gray", "Blue",
            "Green", "Aqua", "Red", "Light Purple", "Yellow", "White" })
    public static int locationButtonColor = 14;

    @Dropdown(name = "DELETE color", category = "Screenshot Message", subcategory = "Colors", options = { "Black",
            "Dark Blue", "Dark Green", "Dark Aqua", "Dark Red", "Dark Purple", "Gold", "Gray", "Dark Gray", "Blue",
            "Green", "Aqua", "Red", "Light Purple", "Yellow", "White" })
    public static int deleteButtonColor = 12;

    @KeyBind(name = "Copy last screenshot", category = "Copy Screenshot", subcategory = "Shortcut")
    public static OneKeyBind copyScreenshotKey = new OneKeyBind();

    @Switch(name = "Show copy confirmation", category = "Copy Screenshot", subcategory = "Feedback")
    public static boolean showCopyConfirmation = true;

    @KeyBind(name = "Open screenshots folder", category = "Open Location", subcategory = "Shortcut")
    public static OneKeyBind openScreenshotsKey = new OneKeyBind();

    @Button(name = "Copy last screenshot", text = "Copy last screenshot", category = "Copy Screenshot", subcategory = "Actions")
    private void copyLastScreenshotButton() {
        ScreenshotActions.copyScreenshot(null);
    }

    @Button(name = "Open screenshots folder", text = "Open screenshots folder", category = "Open Location", subcategory = "Actions")
    private void openScreenshotsFolderButton() {
        ScreenshotActions.openScreenshotsFolder();
    }

    public ScreenshotHelperConfig() {
        super(new Mod(ScreenshotHelperMod.NAME, ModType.UTIL_QOL), "tarotscreenshothelper.json");
        initialize();
    }
}
