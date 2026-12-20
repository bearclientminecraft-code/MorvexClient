package dev.morvex.render.mc;

import dev.morvex.render.mc.gui.RenderTestScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.ClientCommands;          // 26.1 rename: ClientCommandManager -> ClientCommands
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.minecraft.client.Minecraft;

public final class MorvexRender implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        RenderCore.init();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> RenderCore.shutdown());
        WorldHook.register();

        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
            dispatcher.register(ClientCommands.literal("morvexrender")
                .then(ClientCommands.literal("test").executes(ctx -> {
                    Minecraft mc = Minecraft.getInstance();
                    // PORT-VERIFY: 26.2 renamed Minecraft#setScreen to setScreenAndShow
                    mc.execute(() -> mc.setScreenAndShow(new RenderTestScreen()));
                    return 1;
                }))));
    }
}
