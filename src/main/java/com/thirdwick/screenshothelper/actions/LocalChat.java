package com.thirdwick.screenshothelper.actions;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;

public final class LocalChat {
    private LocalChat() {
    }

    public static void send(String message) {
        send(new ChatComponentText(message));
    }

    public static void send(IChatComponent message) {
        Minecraft minecraft = Minecraft.getMinecraft();
        if (minecraft.ingameGUI != null) {
            minecraft.ingameGUI.getChatGUI().printChatMessage(message);
        }
    }
}
