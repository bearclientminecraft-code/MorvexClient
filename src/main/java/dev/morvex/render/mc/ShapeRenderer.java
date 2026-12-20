package dev.morvex.render.mc;

import com.mojang.renderpearl.api.pipeline.RenderPipeline;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.morvex.render.core.CornerRadii;
import dev.morvex.render.core.Gradient;
import dev.morvex.render.core.ShapeSpec;
import dev.morvex.render.core.VertexCodec;
import dev.morvex.render.mc.state.ShapeElementState;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;

/** Turns a ShapeSpec into one ShapeElementState (a single quad; all shape math happens in the fragment shader). */
public final class ShapeRenderer {
    private static final float AA_MARGIN = 2f;

    private final RenderCore core;

    ShapeRenderer(RenderCore core) { this.core = core; }

    public void submit(Render2D r, ShapeSpec s) {
        float hw = s.w * 0.5f, hh = s.h * 0.5f;
        if (!(hw > 0f) || !(hh > 0f) || !finite(s)) return;

        boolean soft = s.mode == VertexCodec.MODE_SOFT || s.mode == VertexCodec.MODE_SOFT_CUTOUT;
        float margin = AA_MARGIN + (soft ? Math.min(s.softness, 63.5f) : 0f);
        float ex = hw + margin, ey = hh + margin;
        float cx = s.x + hw, cy = s.y + hh;
        float cos = (float) Math.cos(s.rotation), sin = (float) Math.sin(s.rotation);

        float[] lx = {-ex, ex, ex, -ex};
        float[] ly = {-ey, -ey, ey, ey};
        float[] pos = new float[8];
        float[] local = new float[8];
        float minX = Float.MAX_VALUE, minY = Float.MAX_VALUE, maxX = -Float.MAX_VALUE, maxY = -Float.MAX_VALUE;
        for (int i = 0; i < 4; i++) {
            float rx = cx + lx[i] * cos - ly[i] * sin;
            float ry = cy + lx[i] * sin + ly[i] * cos;
            r.transform(rx, ry, pos, 2 * i);
            local[2 * i] = lx[i];
            local[2 * i + 1] = ly[i];
            minX = Math.min(minX, pos[2 * i]); maxX = Math.max(maxX, pos[2 * i]);
            minY = Math.min(minY, pos[2 * i + 1]); maxY = Math.max(maxY, pos[2 * i + 1]);
        }
        int bx = (int) Math.floor(minX), by = (int) Math.floor(minY);
        ScreenRectangle bounds = new ScreenRectangle(bx, by, (int) Math.ceil(maxX) - bx, (int) Math.ceil(maxY) - by);

        int[] colors = new int[4];
        if (s.gradient) Gradient.linearCorners(s.gradFrom, s.gradTo, s.gradAngleDeg, hw, hh, margin, colors);
        else System.arraycopy(s.colors, 0, colors, 0, 4);

        int uv2x, uv2y;
        if (s.mode == VertexCodec.MODE_ARC) {
            uv2x = (short) VertexCodec.encodeAngle(s.arcStart);
            uv2y = (short) VertexCodec.encodeSweep(s.arcSweep);
        } else {
            int packed = VertexCodec.packRadii(new CornerRadii(s.tl, s.tr, s.br, s.bl), hw, hh);
            uv2x = VertexCodec.lo16(packed);
            uv2y = VertexCodec.hi16(packed);
        }

        RenderPipeline pipeline = MorvexPipelines.SHAPE;
        TextureSetup setup = TextureSetup.noTexture();
        if (s.glass) {
            GpuTextureView view = core.blur().ensure();
            if (view == null) return; // Render2D.glass() already handled the fallback before getting here
            pipeline = MorvexPipelines.GLASS;
            setup = GpuCompat.textureSetup(view, GpuCompat.linearSampler());
        }

        r.add(new ShapeElementState(pipeline, setup, r.scissor(), bounds, pos, local, colors,
            VertexCodec.encodeExtent(hw), VertexCodec.encodeExtent(hh), uv2x, uv2y,
            VertexCodec.encodeBorderWidth(s.edgeWidth), VertexCodec.encodeSoftness(s.softness), s.mode));
    }

    private static boolean finite(ShapeSpec s) {
        return Float.isFinite(s.x) && Float.isFinite(s.y) && Float.isFinite(s.w) && Float.isFinite(s.h) && Float.isFinite(s.rotation);
    }
}
