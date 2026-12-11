package com.thirdwick.screenshothelper.command;

import cc.polyfrost.oneconfig.utils.commands.annotations.Command;
import cc.polyfrost.oneconfig.utils.commands.annotations.Greedy;
import cc.polyfrost.oneconfig.utils.commands.annotations.Main;
import cc.polyfrost.oneconfig.utils.commands.annotations.SubCommand;
import com.thirdwick.screenshothelper.ScreenshotHelperMod;
import com.thirdwick.screenshothelper.actions.ScreenshotActions;

@Command(value = "shots", description = "Screenshot Helper commands")
public class ShotsCommand {
    @Main
    private void openConfig() {
        ScreenshotHelperMod.config.openGui();
    }

    @SubCommand(description = "Copy the newest screenshot or a named PNG.")
    private void copy(@Greedy String fileName) {
        ScreenshotActions.copyScreenshot(fileName.isEmpty() ? null : fileName);
    }

    @SubCommand(description = "Open the screenshots folder.")
    private void open() {
        ScreenshotActions.openScreenshotsFolder();
    }

    @SubCommand(description = "Ask before deleting a screenshot from the screenshots folder.")
    private void delete(@Greedy String fileName) {
        ScreenshotActions.requestScreenshotDeletion(fileName);
    }

    @SubCommand(description = "Confirm the pending screenshot deletion.")
    private void confirmdelete(String token) {
        ScreenshotActions.confirmScreenshotDeletion(token);
    }

    @SubCommand(description = "Cancel the pending screenshot deletion.")
    private void canceldelete(String token) {
        ScreenshotActions.cancelScreenshotDeletion(token);
    }
}
