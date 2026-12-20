package dev.morvex.render.mc.state;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import com.mojang.blaze3d.vertex.VertexConsumer;

import dev.morvex.render.core.VertexCodec;

/** One SDF shape quad. Vertex payload layout is documented in VertexCodec and shape.vsh. */
public final class ShapeElementState implements GuiElementRenderState {
    private final RenderPipeline pipeline;
    private final TextureSetup textureSetup;
    private final ScreenRectangle scissor;
    private final ScreenRectangle bounds;
    private final float[] pos;      // 4 corners, x,y (already in final GUI space)
    private final float[] local;    // 4 corners, local x,y
    private final int[] colors;     // 4 corners ARGB
    private final int halfX, halfY; // 1/8 px
    private final int uv2x, uv2y;
    private final float nx, ny, nz;

    public ShapeElementState(RenderPipeline pipeline, TextureSetup textureSetup, ScreenRectangle scissor, ScreenRectangle bounds,
                             float[] pos, float[] local, int[] colors, int halfX, int halfY,
                             int uv2x, int uv2y, int edgeByte, int softByte, int modeByte) {
        this.pipeline = pipeline;
        this.textureSetup = textureSetup;
        this.scissor = scissor;
        this.bounds = bounds;
        this.pos = pos;
        this.local = local;
        this.colors = colors;
        this.halfX = halfX;
        this.halfY = halfY;
        this.uv2x = uv2x;
        this.uv2y = uv2y;
        this.nx = VertexCodec.normalForByte(edgeByte);
        this.ny = VertexCodec.normalForByte(softByte);
        this.nz = VertexCodec.normalForByte(modeByte);
    }

    @Override
    public void buildVertices(VertexConsumer vertices) {
        for (int i = 0; i < 4; i++) {
            vertices.addVertex(pos[2 * i], pos[2 * i + 1], 0f)
                .setColor(colors[i])
                .setUv(local[2 * i], local[2 * i + 1])
                .setUv1(halfX, halfY)
                .setUv2(uv2x, uv2y)
                .setNormal(nx, ny, nz);
        }
    }

    @Override public RenderPipeline pipeline() { return pipeline; }
    @Override public TextureSetup textureSetup() { return textureSetup; }
    @Override public ScreenRectangle scissorArea() { return scissor; }
    @Override public ScreenRectangle bounds() { return bounds; }
}
