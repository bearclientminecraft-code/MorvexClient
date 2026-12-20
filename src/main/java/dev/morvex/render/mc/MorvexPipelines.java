package dev.morvex.render.mc;

import com.mojang.renderpearl.api.pipeline.BindGroupLayout;
import com.mojang.renderpearl.api.pipeline.BlendFunction;
import com.mojang.renderpearl.api.pipeline.ColorTargetState;
import com.mojang.renderpearl.api.pipeline.CompareOp;
import com.mojang.renderpearl.api.pipeline.DepthStencilState;
import com.mojang.renderpearl.api.pipeline.PrimitiveTopology;
import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.pipeline.UniformType;
import com.mojang.renderpearl.api.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import net.minecraft.client.renderer.BindGroupLayouts;
import net.minecraft.resources.Identifier;

/**
 * All custom RenderPipelines (26.3 RenderPearl API). The GUI bind group order matches vanilla's own
 * GUI snippet: Projection, DynamicTransforms, then the texture sampler. Shaders are compiled lazily by
 * the pipeline cache on first use.
 */
public final class MorvexPipelines {
    private MorvexPipelines() {}

    public static final String NAMESPACE = "morvex_render";

    /** Shared vertex layout for shape and textured pipelines (fields repurposed, see VertexCodec). */
    public static final VertexFormat UI_FORMAT = DefaultVertexFormat.ENTITY;

    /** BlurInfo is a private uniform block of this mod (see blur_down.fsh / blur_up.fsh). */
    public static final BindGroupLayout BLUR_INFO =
        BindGroupLayout.builder().withUniform("BlurInfo", UniformType.UNIFORM_BUFFER).build();

    public static final RenderPipeline SHAPE = gui("pipeline/shape", "core/shape", "core/shape")
        .build();

    public static final RenderPipeline GLASS = gui("pipeline/glass", "core/shape", "core/glass")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .build();

    public static final RenderPipeline TEXTURED = gui("pipeline/textured", "core/textured", "core/textured")
        .withBindGroupLayout(BindGroupLayouts.SAMPLER0)
        .build();

    public static final RenderPipeline BLUR_DOWN = blur("blur_down");
    public static final RenderPipeline BLUR_UP = blur("blur_up");

    // World pipelines reuse vanilla's position_color shaders: only depth behaviour differs.
    public static final RenderPipeline WORLD_QUADS_DEPTH = worldQuads("world_quads_depth", CompareOp.GREATER_THAN_OR_EQUAL);
    public static final RenderPipeline WORLD_QUADS_NO_DEPTH = worldQuads("world_quads_no_depth", CompareOp.ALWAYS_PASS);

    /** Forces class initialization (and therefore registration). Idempotent. */
    public static void init() {}

    /** Projection + DynamicTransforms + blend, no depth: the standard GUI setup. */
    private static RenderPipeline.Builder gui(String location, String vertexShader, String fragmentShader) {
        return RenderPipeline.builder()
            .withLocation(id(location))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(id(vertexShader))
            .withFragmentShader(id(fragmentShader))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withCull(false)
            .withVertexBinding(0, UI_FORMAT)
            .withPrimitiveTopology(PrimitiveTopology.QUADS);
    }

    private static RenderPipeline blur(String name) {
        return RenderPipeline.builder()
            .withLocation(id("pipeline/" + name))
            .withBindGroupLayout(BindGroupLayouts.IN_SAMPLER)
            .withBindGroupLayout(BLUR_INFO)
            .withVertexShader(id("core/blur"))
            .withFragmentShader(id("core/" + name))
            .withColorTargetState(ColorTargetState.DEFAULT)
            .withDepthStencilState(new DepthStencilState(CompareOp.ALWAYS_PASS, false))
            .withCull(false)
            .withPrimitiveTopology(PrimitiveTopology.TRIANGLES)
            .build();
    }

    private static RenderPipeline worldQuads(String name, CompareOp depth) {
        return RenderPipeline.builder()
            .withLocation(id("pipeline/" + name))
            .withBindGroupLayout(BindGroupLayouts.PROJECTION)
            .withBindGroupLayout(BindGroupLayouts.DYNAMIC_TRANSFORMS)
            .withVertexShader(Identifier.withDefaultNamespace("core/position_color"))
            .withFragmentShader(Identifier.withDefaultNamespace("core/position_color"))
            .withColorTargetState(new ColorTargetState(BlendFunction.TRANSLUCENT))
            .withDepthStencilState(new DepthStencilState(depth, false))
            .withCull(false)
            .withVertexBinding(0, DefaultVertexFormat.POSITION_COLOR)
            .withPrimitiveTopology(PrimitiveTopology.QUADS)
            .build();
    }

    private static Identifier id(String path) { return Identifier.fromNamespaceAndPath(NAMESPACE, path); }
}
