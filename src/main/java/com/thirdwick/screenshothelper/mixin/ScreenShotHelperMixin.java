package com.thirdwick.screenshothelper.mixin;

import java.io.File;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ChatComponentTranslation;
import net.minecraft.util.IChatComponent;
import net.minecraft.util.ScreenShotHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import com.thirdwick.screenshothelper.config.ScreenshotHelperConfig;
import com.thirdwick.screenshothelper.message.ScreenshotMessageBuilder;
import com.thirdwick.screenshothelper.naming.ScreenshotNameFormatter;

@Mixin(ScreenShotHelper.class)
public abstract class ScreenShotHelperMixin {
    @Redirect(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/ScreenShotHelper;getTimestampedPNGFileForDirectory(Ljava/io/File;)Ljava/io/File;"))
    private static File tarotscreenshothelper$renameScreenshot(File screenshotsDirectory) {
        return ScreenshotNameFormatter.createScreenshotFile(screenshotsDirectory, new java.util.Date());
    }

    @Inject(method = "saveScreenshot(Ljava/io/File;Ljava/lang/String;IILnet/minecraft/client/shader/Framebuffer;)Lnet/minecraft/util/IChatComponent;", at = @At("RETURN"), cancellable = true)
    private static void tarotscreenshothelper$replaceScreenshotMessage(File gameDirectory, String screenshotName,
            int width, int height, Framebuffer framebuffer, CallbackInfoReturnable<IChatComponent> callback) {
        File screenshotFile = ScreenshotNameFormatter.consumeLastScreenshotFile();
        IChatComponent result = callback.getReturnValue();
        if (screenshotFile == null || !(result instanceof ChatComponentTranslation)
                || !"screenshot.success".equals(((ChatComponentTranslation) result).getKey())
                || !ScreenshotHelperConfig.useCustomScreenshotMessage) {
            return;
        }
        callback.setReturnValue(ScreenshotMessageBuilder.create(screenshotFile));
    }
}
