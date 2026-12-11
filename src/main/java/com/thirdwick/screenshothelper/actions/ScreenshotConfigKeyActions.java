package com.thirdwick.screenshothelper.actions;

import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;

final class ScreenshotConfigKeyActions {
    private ScreenshotConfigKeyActions() {
    }

    static void register() {
        if (ScreenshotHelperConfig.copyScreenshotKey != null) {
            ScreenshotHelperConfig.copyScreenshotKey.setRunnable(() -> ScreenshotActions.copyScreenshot(null));
        }
        if (ScreenshotHelperConfig.openScreenshotsKey != null) {
            ScreenshotHelperConfig.openScreenshotsKey.setRunnable(ScreenshotActions::openScreenshotsFolder);
        }
    }
}
