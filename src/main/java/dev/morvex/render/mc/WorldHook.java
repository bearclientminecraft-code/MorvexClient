package dev.morvex.render.mc;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;   // PORT-VERIFY: 26.1 rename of WorldRenderEvents
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * The only place that talks to Fabric's level-render events.
 *
 * Draws the primitives collected in {@link WorldRenderer} at the end of the translucent-features stage
 * (the closest equivalent of the old WorldRenderEvents.AFTER_TRANSLUCENT).
 *
 * PORT-VERIFY (not compiled against 26.3; the names below come from public 26.1/26.2 Fabric API docs):
 *  - event: LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES (alternatives: AFTER_SOLID_FEATURES, BEFORE_TRANSLUCENT_TERRAIN);
 *  - context accessors: poseStack() and bufferSource() (old matrices()/consumers());
 *  - the pose stack at this stage must map camera-relative coordinates to clip space. If the stack is
 *    identity (view rotation kept separately), multiply by the view matrix from the context's level state first;
 *  - camera position: Camera#position() (old getCameraPos()).
 * If the vertices are not drawn, first check that the consumer is flushed by vanilla after this stage;
 * otherwise switch to a submit on COLLECT_SUBMITS.
 */
final class WorldHook {
    private WorldHook() {}

    static void register() {
        LevelRenderEvents.AFTER_TRANSLUCENT_FEATURES.register(ctx -> {
            WorldRenderer w = RenderCore.get().world();
            if (!w.hasPending()) return;
            if (ctx.submitNodeCollector() == null) { w.discard(); return; }
            Vec3 cam = Minecraft.getInstance().gameRenderer.mainCamera().position();
            w.flush(ctx.poseStack(), ctx.submitNodeCollector(), cam);
        });
    }
}
