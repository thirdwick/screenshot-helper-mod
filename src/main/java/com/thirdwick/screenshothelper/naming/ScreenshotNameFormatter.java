package com.thirdwick.screenshothelper.naming;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.server.integrated.IntegratedServer;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

public final class ScreenshotNameFormatter {
    private static final int MAX_FILE_NAME_LENGTH = 99;
    private static final String EXTENSION = ".png";
    private static final ThreadLocal<File> LAST_SCREENSHOT_FILE = new ThreadLocal<>();

    private ScreenshotNameFormatter() {
    }

    public static File createScreenshotFile(File screenshotsDirectory, Date now) {
        Minecraft minecraft = Minecraft.getMinecraft();
        String server = getCurrentName(minecraft);
        String world = getWorldName(minecraft, server);
        String date = formatDate(now);
        String time = formatTime(now);

        String template = ScreenshotHelperConfig.nameTemplate == null ? "{server}_{date}_{time}"
                : ScreenshotHelperConfig.nameTemplate;
        String expanded = template.replace("{server}", server).replace("{date}", date).replace("{time}", time)
                .replace("{world}", world);
        String baseName = sanitize(expanded);
        if (baseName.isEmpty()) {
            baseName = "screenshot";
        }

        int suffixNumber = 1;
        while (true) {
            String suffix = suffixNumber == 1 ? "" : "_" + suffixNumber;
            int baseLength = Math.max(1, MAX_FILE_NAME_LENGTH - EXTENSION.length() - suffix.length());
            String truncatedBase = truncate(baseName, baseLength);
            File candidate = new File(screenshotsDirectory, truncatedBase + suffix + EXTENSION);
            if (!candidate.exists()) {
                LAST_SCREENSHOT_FILE.set(candidate);
                return candidate;
            }
            suffixNumber++;
        }
    }

    public static File consumeLastScreenshotFile() {
        File screenshotFile = LAST_SCREENSHOT_FILE.get();
        LAST_SCREENSHOT_FILE.remove();
        return screenshotFile;
    }

    private static String getCurrentName(Minecraft minecraft) {
        if (minecraft.theWorld == null) {
            return "menu";
        }
        if (minecraft.isSingleplayer()) {
            return "singleplayer";
        }

        ServerData serverData = minecraft.getCurrentServerData();
        if (serverData == null) {
            return "menu";
        }

        switch (ScreenshotHelperConfig.serverNameStyle) {
        case 1:
            return toShortAddress(serverData.serverIP);
        case 2:
            return serverData.serverIP == null ? "server" : serverData.serverIP;
        default:
            if (serverData.serverName != null) {
                return serverData.serverName;
            }
            return serverData.serverIP == null ? "server" : serverData.serverIP;
        }
    }

    private static String getWorldName(Minecraft minecraft, String server) {
        if (!"singleplayer".equals(server)) {
            return server;
        }
        IntegratedServer integratedServer = minecraft.getIntegratedServer();
        if (integratedServer == null || integratedServer.getFolderName() == null) {
            return "singleplayer";
        }
        return integratedServer.getFolderName();
    }

    private static String toShortAddress(String address) {
        if (address == null || address.isEmpty()) {
            return "server";
        }

        String host = address;
        if (host.startsWith("[")) {
            int closingBracket = host.indexOf(']');
            if (closingBracket >= 0) {
                host = host.substring(1, closingBracket);
            }
        } else {
            int colon = host.lastIndexOf(':');
            if (colon >= 0 && host.indexOf(':') == colon) {
                host = host.substring(0, colon);
            }
        }

        host = host.toLowerCase(Locale.ROOT);
        for (String prefix : new String[] { "mc.", "play.", "www." }) {
            if (host.startsWith(prefix)) {
                host = host.substring(prefix.length());
                break;
            }
        }

        int finalDot = host.lastIndexOf('.');
        if (finalDot > 0) {
            host = host.substring(0, finalDot);
        }
        return host;
    }

    private static String formatDate(Date date) {
        String[] formats = { "yyyy-MM-dd", "dd-MM-yyyy", "MM-dd-yyyy" };
        int index = validIndex(ScreenshotHelperConfig.dateFormat, formats.length);
        return new SimpleDateFormat(formats[index], Locale.ROOT).format(date);
    }

    private static String formatTime(Date date) {
        String pattern = ScreenshotHelperConfig.timeFormat == 0 ? "HH-mm-ss" : "hh-mm-ssa";
        return new SimpleDateFormat(pattern, Locale.ROOT).format(date);
    }

    private static int validIndex(int index, int length) {
        return index >= 0 && index < length ? index : 0;
    }

    private static String sanitize(String name) {
        return name.replaceAll("[\\\\/:*?\"<>|]", "_");
    }

    private static String truncate(String value, int maxLength) {
        if (value.length() <= maxLength) {
            return value;
        }
        int end = maxLength;
        if (Character.isHighSurrogate(value.charAt(end - 1)) && Character.isLowSurrogate(value.charAt(end))) {
            end--;
        }
        return value.substring(0, end);
    }
}
