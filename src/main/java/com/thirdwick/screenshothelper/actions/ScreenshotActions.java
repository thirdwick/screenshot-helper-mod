package com.thirdwick.screenshothelper.actions;

import java.awt.AWTError;
import java.awt.Desktop;
import java.awt.HeadlessException;
import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.RejectedExecutionException;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.event.ClickEvent;
import net.minecraft.event.HoverEvent;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.IChatComponent;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

public final class ScreenshotActions {
    private static final long DELETE_CONFIRMATION_TIMEOUT_MILLIS = 30000L;
    private static File pendingDeleteFile;
    private static long pendingDeleteExpiresAt;
    private static String pendingDeleteToken;

    private ScreenshotActions() {
    }

    public static void copyScreenshot(String requestedFileName) {
        if (requestedFileName != null && !isPlainFileName(requestedFileName)) {
            LocalChat.send("Could not copy screenshot: use a plain file name inside the screenshots folder.");
            return;
        }

        final Minecraft minecraft = Minecraft.getMinecraft();
        final File screenshotsDirectory = new File(minecraft.mcDataDir, "screenshots");
        try {
            CompletableFuture.runAsync(() -> copyOnWorker(minecraft, screenshotsDirectory, requestedFileName));
        } catch (RejectedExecutionException exception) {
            LocalChat.send("Could not start copying the screenshot: "
                    + messageFor(exception, "the background copy task could not be started"));
        }
    }

    private static void copyOnWorker(Minecraft minecraft, File screenshotsDirectory, String requestedFileName) {
        try {
            File screenshot = requestedFileName == null ? findNewestScreenshot(screenshotsDirectory)
                    : new File(screenshotsDirectory, requestedFileName);
            if (screenshot == null) {
                notifyOnMainThread(minecraft, "No screenshots found in the screenshots folder.");
                return;
            }
            if (!isScreenshotInsideDirectory(screenshotsDirectory, screenshot) || !screenshot.isFile()) {
                String message = requestedFileName == null ? "The newest screenshot could not be found."
                        : "Screenshot not found: " + requestedFileName;
                notifyOnMainThread(minecraft, message);
                return;
            }

            BufferedImage image = ImageIO.read(screenshot);
            if (image == null) {
                throw new IOException("the file is not a readable PNG image");
            }

            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(new ImageTransferable(image), null);
            if (ScreenshotHelperConfig.showCopyConfirmation) {
                notifyOnMainThread(minecraft, "Copied screenshot");
            }
        } catch (IOException exception) {
            notifyOnMainThread(minecraft,
                    "Could not copy screenshot: " + messageFor(exception, "the clipboard is unavailable"));
        } catch (IllegalStateException | SecurityException | HeadlessException exception) {
            notifyOnMainThread(minecraft,
                    "Could not copy screenshot: " + messageFor(exception, "the clipboard is unavailable"));
        } catch (AWTError error) {
            notifyOnMainThread(minecraft,
                    "Could not copy screenshot: " + messageFor(error, "the clipboard is unavailable"));
        }
    }

    private static File findNewestScreenshot(File screenshotsDirectory) {
        File[] screenshots = screenshotsDirectory
                .listFiles(file -> file.isFile() && file.getName().toLowerCase(Locale.ROOT).endsWith(".png"));
        if (screenshots == null || screenshots.length == 0) {
            return null;
        }
        return Arrays.stream(screenshots).max(Comparator.comparingLong(File::lastModified)).orElse(null);
    }

    private static boolean isPlainFileName(String fileName) {
        return !fileName.isEmpty() && !fileName.contains("..") && fileName.indexOf('/') < 0
                && fileName.indexOf('\\') < 0 && fileName.indexOf(':') < 0 && !new File(fileName).isAbsolute()
                && fileName.equals(new File(fileName).getName()) && fileName.toLowerCase(Locale.ROOT).endsWith(".png");
    }

    private static boolean isScreenshotInsideDirectory(File directory, File screenshot) throws IOException {
        return screenshot.getCanonicalFile().getParentFile().equals(directory.getCanonicalFile());
    }

    private static String messageFor(Throwable exception, String fallback) {
        String message = exception.getMessage();
        return message == null || message.trim().isEmpty() ? fallback : message;
    }

    private static void notifyOnMainThread(Minecraft minecraft, String message) {
        minecraft.addScheduledTask(() -> LocalChat.send(message));
    }

    public static void openScreenshotsFolder() {
        Minecraft minecraft = Minecraft.getMinecraft();
        File screenshotsDirectory = new File(minecraft.mcDataDir, "screenshots");
        try {
            CompletableFuture.runAsync(() -> openFolderOnWorker(minecraft, screenshotsDirectory));
        } catch (RejectedExecutionException exception) {
            LocalChat.send(openFailure(screenshotsDirectory, exception));
        }
    }

    private static void openFolderOnWorker(Minecraft minecraft, File folder) {
        try {
            if (!folder.exists() && !folder.mkdirs()) {
                throw new IOException("the folder could not be created");
            }
            try {
                if (Desktop.isDesktopSupported()) {
                    Desktop.getDesktop().open(folder);
                    return;
                }
            } catch (IOException | UnsupportedOperationException | IllegalArgumentException | SecurityException
                    | AWTError ignored) {
            }
            openWithPlatformCommand(folder);
        } catch (IOException | InterruptedException | SecurityException | UnsupportedOperationException exception) {
            if (exception instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            notifyOnMainThread(minecraft, openFailure(folder, exception));
        } catch (AWTError error) {
            notifyOnMainThread(minecraft, openFailure(folder, error));
        }
    }

    private static void openWithPlatformCommand(File folder) throws IOException, InterruptedException {
        String osName = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
        ProcessBuilder processBuilder;
        if (osName.startsWith("win")) {
            processBuilder = new ProcessBuilder("explorer.exe", folder.getAbsolutePath());
        } else if (osName.contains("mac")) {
            processBuilder = new ProcessBuilder("open", folder.getAbsolutePath());
        } else if (osName.contains("linux")) {
            processBuilder = new ProcessBuilder("xdg-open", folder.getAbsolutePath());
        } else {
            throw new IOException("no folder-opening command is available for this operating system");
        }

        Process process = processBuilder.start();
        if (process.waitFor() != 0) {
            throw new IOException("the operating system could not open the folder");
        }
    }

    private static String openFailure(File folder, Throwable exception) {
        return "Could not open screenshots folder at " + folder.getAbsolutePath() + ": "
                + messageFor(exception, "the folder could not be opened");
    }

    public static void requestScreenshotDeletion(String fileName) {
        if (!isPlainFileName(fileName)) {
            LocalChat.send("Could not delete screenshot: use a plain PNG file name from the screenshots folder.");
            return;
        }

        File screenshotsDirectory = new File(Minecraft.getMinecraft().mcDataDir, "screenshots");
        File screenshot = new File(screenshotsDirectory, fileName);
        try {
            if (!isScreenshotInsideDirectory(screenshotsDirectory, screenshot) || !screenshot.isFile()) {
                LocalChat.send("Screenshot not found: " + fileName);
                return;
            }
        } catch (IOException | SecurityException exception) {
            LocalChat.send("Could not verify screenshot: " + messageFor(exception, "file access was denied"));
            return;
        }

        if (!ScreenshotHelperConfig.confirmBeforeDelete) {
            deleteScreenshot(screenshot);
            return;
        }

        String confirmationToken = UUID.randomUUID().toString();
        synchronized (ScreenshotActions.class) {
            pendingDeleteFile = screenshot;
            pendingDeleteExpiresAt = System.currentTimeMillis() + DELETE_CONFIRMATION_TIMEOUT_MILLIS;
            pendingDeleteToken = confirmationToken;
        }
        LocalChat.send(createDeleteConfirmation(fileName, confirmationToken));
    }

    public static void confirmScreenshotDeletion(String token) {
        File screenshot;
        synchronized (ScreenshotActions.class) {
            if (pendingDeleteFile == null || System.currentTimeMillis() > pendingDeleteExpiresAt) {
                pendingDeleteFile = null;
                pendingDeleteExpiresAt = 0L;
                pendingDeleteToken = null;
                LocalChat.send("There is no pending screenshot deletion to confirm.");
                return;
            }
            if (!pendingDeleteToken.equals(token)) {
                LocalChat.send("That delete confirmation is no longer active.");
                return;
            }
            screenshot = pendingDeleteFile;
            pendingDeleteFile = null;
            pendingDeleteExpiresAt = 0L;
            pendingDeleteToken = null;
        }

        deleteScreenshot(screenshot);
    }

    private static void deleteScreenshot(File screenshot) {
        Minecraft minecraft = Minecraft.getMinecraft();
        File screenshotsDirectory = new File(minecraft.mcDataDir, "screenshots");
        try {
            CompletableFuture.runAsync(() -> deleteScreenshotOnWorker(minecraft, screenshotsDirectory, screenshot));
        } catch (RejectedExecutionException exception) {
            LocalChat.send("Could not start deleting the screenshot: "
                    + messageFor(exception, "the background delete task could not be started"));
        }
    }

    public static void cancelScreenshotDeletion(String token) {
        synchronized (ScreenshotActions.class) {
            if (pendingDeleteFile == null || System.currentTimeMillis() > pendingDeleteExpiresAt) {
                pendingDeleteFile = null;
                pendingDeleteExpiresAt = 0L;
                pendingDeleteToken = null;
                LocalChat.send("There is no pending screenshot deletion to cancel.");
                return;
            }
            if (!pendingDeleteToken.equals(token)) {
                LocalChat.send("That delete confirmation is no longer active.");
                return;
            }
            pendingDeleteFile = null;
            pendingDeleteExpiresAt = 0L;
            pendingDeleteToken = null;
        }
        LocalChat.send("Screenshot deletion cancelled.");
    }

    private static void deleteScreenshotOnWorker(Minecraft minecraft, File screenshotsDirectory, File screenshot) {
        try {
            if (!isPlainFileName(screenshot.getName()) || !isScreenshotInsideDirectory(screenshotsDirectory, screenshot)
                    || !screenshot.isFile()) {
                notifyOnMainThread(minecraft, "Screenshot no longer exists in the screenshots folder.");
                return;
            }
            Files.delete(screenshot.toPath());
            notifyOnMainThread(minecraft, "Deleted screenshot: " + screenshot.getName());
        } catch (IOException | SecurityException exception) {
            notifyOnMainThread(minecraft,
                    "Could not delete screenshot: " + messageFor(exception, "file access was denied"));
        }
    }

    private static IChatComponent createDeleteConfirmation(String fileName, String token) {
        ChatComponentText message = new ChatComponentText("Delete screenshot " + fileName + "? ");
        ChatComponentText confirm = new ChatComponentText("[CONFIRM]");
        confirm.getChatStyle().setColor(net.minecraft.util.EnumChatFormatting.RED).setBold(true)
                .setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shots confirmdelete " + token))
                .setChatHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                        new ChatComponentText("Permanently delete this screenshot")));
        ChatComponentText cancel = new ChatComponentText("[CANCEL]");
        cancel.getChatStyle().setColor(net.minecraft.util.EnumChatFormatting.GRAY).setBold(true)
                .setChatClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/shots canceldelete " + token))
                .setChatHoverEvent(
                        new HoverEvent(HoverEvent.Action.SHOW_TEXT, new ChatComponentText("Keep this screenshot")));
        message.appendSibling(confirm);
        message.appendSibling(new ChatComponentText(" "));
        message.appendSibling(cancel);
        return message;
    }

    private static final class ImageTransferable implements Transferable {
        private final BufferedImage image;

        private ImageTransferable(BufferedImage image) {
            this.image = image;
        }

        @Override
        public DataFlavor[] getTransferDataFlavors() {
            return new DataFlavor[] { DataFlavor.imageFlavor };
        }

        @Override
        public boolean isDataFlavorSupported(DataFlavor flavor) {
            return DataFlavor.imageFlavor.equals(flavor);
        }

        @Override
        public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
            if (!isDataFlavorSupported(flavor)) {
                throw new UnsupportedFlavorException(flavor);
            }
            return image;
        }
    }

}
