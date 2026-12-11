package com.thirdwick.screenshothelper.message;

import java.io.File;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IChatComponent;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

public final class ScreenshotMessageBuilder {
    private static final EnumChatFormatting[] COLORS = { EnumChatFormatting.BLACK, EnumChatFormatting.DARK_BLUE,
            EnumChatFormatting.DARK_GREEN, EnumChatFormatting.DARK_AQUA, EnumChatFormatting.DARK_RED,
            EnumChatFormatting.DARK_PURPLE, EnumChatFormatting.GOLD, EnumChatFormatting.GRAY,
            EnumChatFormatting.DARK_GRAY, EnumChatFormatting.BLUE, EnumChatFormatting.GREEN, EnumChatFormatting.AQUA,
            EnumChatFormatting.RED, EnumChatFormatting.LIGHT_PURPLE, EnumChatFormatting.YELLOW,
            EnumChatFormatting.WHITE };

    private ScreenshotMessageBuilder() {
    }

    public static IChatComponent create(File screenshotFile) {
        String fileName = screenshotFile.getName();
        ChatComponentText message = new ChatComponentText("Screenshot taken");
        message.getChatStyle().setColor(color(ScreenshotHelperConfig.messageTextColor))
                .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(fileName)));

        if (ScreenshotHelperConfig.showFileNameInMessage) {
            appendText(message, " " + fileName, color(ScreenshotHelperConfig.messageTextColor));
        }
        if (ScreenshotHelperConfig.showOpenButton) {
            appendButton(message, "[OPEN]", ScreenshotHelperConfig.openButtonColor, "Open screenshot",
                    new ClickEvent(ClickEvent.Action.OPEN_FILE, screenshotFile.getAbsolutePath()));
        }
        if (ScreenshotHelperConfig.showCopyButton) {
            appendButton(message, "[COPY]", ScreenshotHelperConfig.copyButtonColor, "Copy to clipboard",
                    new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shots copy " + fileName));
        }
        if (ScreenshotHelperConfig.showLocationButton) {
            appendButton(message, "[LOCATION]", ScreenshotHelperConfig.locationButtonColor, "Open screenshots folder",
                    new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shots open"));
        }
        if (ScreenshotHelperConfig.showDeleteButton) {
            appendButton(message, "[DELETE]", ScreenshotHelperConfig.deleteButtonColor, "Delete screenshot",
                    new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shots delete " + fileName));
        }
        return message;
    }

    private static void appendButton(ChatComponentText message, String label, int colorIndex, String hoverText,
            ClickEvent clickEvent) {
        message.appendSibling(new ChatComponentText(" "));
        ChatComponentText button = new ChatComponentText(label);
        button.getChatStyle().setColor(color(colorIndex)).setBold(true).setChatClickEvent(clickEvent)
                .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText(hoverText)));
        message.appendSibling(button);
    }

    private static void appendText(ChatComponentText message, String text, EnumChatFormatting color) {
        ChatComponentText component = new ChatComponentText(text);
        component.getChatStyle().setColor(color);
        message.appendSibling(component);
    }

    private static EnumChatFormatting color(int index) {
        return index >= 0 && index < COLORS.length ? COLORS[index] : EnumChatFormatting.WHITE;
    }
}
