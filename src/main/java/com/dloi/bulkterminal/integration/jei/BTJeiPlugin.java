package com.dloi.bulkterminal.integration.jei;

import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.registration.IGuiHandlerRegistration;
import mezz.jei.api.runtime.IJeiRuntime;

import net.minecraft.resources.ResourceLocation;

import com.dloi.bulkterminal.BulkTerminal;
import com.dloi.bulkterminal.client.BulkTerminalScreen;

/** 仅由 JEI 的插件扫描器加载；通用初始化代码不引用本类。 */
@JeiPlugin
public final class BTJeiPlugin implements IModPlugin {
    private static final ResourceLocation ID = BulkTerminal.makeId("jei_plugin");

    @Override
    public ResourceLocation getPluginUid() {
        return ID;
    }

    @Override
    public void registerGuiHandlers(IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(
                BulkTerminalScreen.class,
                new BulkTerminalGhostIngredientHandler());
    }

    @Override
    public void onRuntimeAvailable(IJeiRuntime runtime) {
        BookmarkTerminalIntegration.setRuntime(runtime);
    }

    @Override
    public void onRuntimeUnavailable() {
        BookmarkTerminalIntegration.clearRuntime();
    }
}
