package dev.morvex.render.mc;

import com.mojang.renderpearl.api.textures.GpuTextureView;
import dev.morvex.render.core.VertexCodec;
import dev.morvex.render.mc.state.QuadBatchState;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.Identifier;

/** Draws textures (icons, images) with optional rounded-corner mask and tint. */
public final class TextureRenderer {
    TextureRenderer() {}

    public void draw(Render2D r, Identifier id, float x, float y, float w, float h,
                     float u0, float v0, float u1, float v1, int tint, float radius) {
        if (!(w > 0f) || !(h > 0f)) return;
        AbstractTexture tex = Minecraft.getInstance().getTextureManager().getTexture(id);
        GpuTextureView view = tex.getTextureView();
        float maxR = Math.min(w, h) * 0.5f;
        QuadBatchState batch = new QuadBatchState(MorvexPipelines.TEXTURED, GpuCompat.textureSetup(view, tex.getSampler()), r.scissor(),
            tint, VertexCodec.encodeRadius127(Math.min(radius, maxR), maxR), radius > 0f);
        float[] p = new float[4];
        r.transform(x, y, p, 0);
        r.transform(x + w, y + h, p, 2);
        batch.add(p[0], p[1], p[2], p[3], u0, v0, u1, v1);
        r.add(batch);
    }
}
