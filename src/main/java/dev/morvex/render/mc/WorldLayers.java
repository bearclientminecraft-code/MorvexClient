package dev.morvex.render.mc;

import net.minecraft.client.renderer.rendertype.RenderSetup;   // PORT-VERIFY: package (26.1 moved render types into .rendertype)
import net.minecraft.client.renderer.rendertype.RenderType;    // PORT-VERIFY: package

/**
 * RenderTypes wrapping the world pipelines (Mojang names; yarn RenderLayer == RenderType).
 * Depth-tested vs through-walls.
 * PORT-VERIFY: RenderType.create(String, RenderSetup) and RenderSetup.Builder#createRenderSetup() (yarn build()).
 */
public final class WorldLayers {
    private WorldLayers() {}

    public static final RenderType QUADS_DEPTH = RenderType.create("morvex_world_quads_depth",
        RenderSetup.builder(MorvexPipelines.WORLD_QUADS_DEPTH).createRenderSetup());

    public static final RenderType QUADS_NO_DEPTH = RenderType.create("morvex_world_quads_no_depth",
        RenderSetup.builder(MorvexPipelines.WORLD_QUADS_NO_DEPTH).createRenderSetup());
}
