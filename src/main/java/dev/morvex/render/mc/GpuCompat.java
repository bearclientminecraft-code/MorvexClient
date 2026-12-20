package dev.morvex.render.mc;

import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.buffers.GpuBuffer;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.AddressMode;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.util.Optional;
import java.util.OptionalDouble;

/**
 * Every call into the version-sensitive GPU abstraction lives here (or in MorvexPipelines /
 * WorldLayers / WorldHook / GlyphAtlas). Ported to 26.3, where the old blaze3d GPU layer was replaced
 * by RenderPearl (com.mojang.renderpearl.api): textures, buffers, render passes and pipelines.
 */
public final class GpuCompat {
    private GpuCompat() {}

    public static final GpuFormat COLOR_FORMAT = GpuFormat.RGBA8_UNORM;
    public static final GpuFormat DEPTH_FORMAT = GpuFormat.D32_FLOAT;

    private static GpuSampler linear, nearest;

    /** Bilinear clamp-to-edge sampler, created once. Closed by {@link #closeSamplers()}. */
    public static GpuSampler linearSampler() {
        if (linear == null) linear = create(FilterMode.LINEAR);
        return linear;
    }

    public static GpuSampler nearestSampler() {
        if (nearest == null) nearest = create(FilterMode.NEAREST);
        return nearest;
    }

    private static GpuSampler create(FilterMode f) {
        return RenderSystem.getDevice().createSampler(AddressMode.CLAMP_TO_EDGE, AddressMode.CLAMP_TO_EDGE, f, f, 1, OptionalDouble.empty());
    }

    public static void closeSamplers() {
        if (linear != null) { linear.close(); linear = null; }
        if (nearest != null) { nearest.close(); nearest = null; }
    }

    public static RenderTarget newFramebuffer(String name, int w, int h) {
        return new TextureTarget(name, w, h, COLOR_FORMAT, DEPTH_FORMAT);
    }

    public static GpuTextureView colorView(RenderTarget fb) { return fb.getColorTextureView(); }

    /** Texture in slot Sampler0 only. */
    public static TextureSetup textureSetup(GpuTextureView v, GpuSampler s) { return TextureSetup.singleTexture(v, s); }

    public static RenderPass beginPass(String label, RenderTarget target) {
        return RenderSystem.getDevice().createCommandEncoder()
            .createRenderPass(() -> label, target.getColorTextureView(), Optional.empty());
    }

    public static void bindTexture(RenderPass pass, String name, GpuTextureView view, GpuSampler sampler) {
        pass.setUniform(name, view, sampler);
    }

    /** std140 uniform block of 4 floats (16 bytes). */
    public static GpuBuffer createUniform(String label, float a, float b, float c, float d) {
        ByteBuffer buf = ByteBuffer.allocateDirect(16).order(ByteOrder.nativeOrder());
        buf.putFloat(a).putFloat(b).putFloat(c).putFloat(d).flip();
        return RenderSystem.getDevice().createBuffer(() -> label, GpuBuffer.USAGE_UNIFORM, buf);
    }

    public static void setUniform(RenderPass pass, String name, GpuBuffer buffer) { pass.setUniform(name, buffer); }

    /**
     * Needs the access widener for GuiGraphicsExtractor#guiRenderState (private in 26.x, no public getter;
     * NeoForge adds submitGuiElementRenderState, Fabric does not).
     */
    public static void addElement(GuiGraphicsExtractor ctx, GuiElementRenderState state) { ctx.guiRenderState.addGuiElement(state); }
}
