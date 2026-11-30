package com.lightning.northstar.client.renderer.effect;

import com.lightning.northstar.content.NorthstarTextures;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.math.Axis;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class HyperspaceEffects extends SpaceEffects {

    private static final int CYLINDER_SEGMENTS = 64;
    private static final float CYLINDER_RADIUS = 256;
    private static final float CYLINDER_HALF_HEIGHT = 8192;
    private static final float ROTATION_DEGREES_PER_TICK = 4;
    private static final VertexBuffer OUTER_CYLINDER = createCylinder();
    private static final VertexBuffer INNER_CYLINDER = createCylinder();

    public HyperspaceEffects() {
        super(false);
    }

    @Override
    public boolean renderSky(ClientLevel level, int ticks, float partialTick, Matrix4f modelViewMatrix, Camera camera, Matrix4f projectionMatrix, boolean isFoggy, Runnable skyFogSetup) {
        PoseStack pose = new PoseStack();
        pose.mulPose(modelViewMatrix);

        FogRenderer.setupNoFog();
        RenderSystem.enableBlend();
        RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE_MINUS_SRC_ALPHA,
                GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
        RenderSystem.depthMask(false);
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderTexture(0, NorthstarTextures.HYPERSPACE);
        RenderSystem.setShaderColor(1, 1, 1, 1);

        float rotation = (ticks + partialTick) * ROTATION_DEGREES_PER_TICK;

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(rotation));
        OUTER_CYLINDER.bind();
        OUTER_CYLINDER.drawWithShader(pose.last().pose(), projectionMatrix, GameRenderer.getPositionTexShader());
        pose.popPose();

        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(-rotation));
        INNER_CYLINDER.bind();
        INNER_CYLINDER.drawWithShader(pose.last().pose(), projectionMatrix, GameRenderer.getPositionTexShader());
        pose.popPose();

        VertexBuffer.unbind();

        RenderSystem.enableCull();
        RenderSystem.depthMask(true);
        RenderSystem.disableBlend();
        skyFogSetup.run();

        renderStars(pose, projectionMatrix, skyFogSetup, 1);
        return true;
    }

    private static VertexBuffer createCylinder() {
        BufferBuilder builder = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
        for (int segment = 0; segment < CYLINDER_SEGMENTS; segment++) {
            double angle0 = Math.PI * 2 * segment / CYLINDER_SEGMENTS;
            double angle1 = Math.PI * 2 * (segment + 1) / CYLINDER_SEGMENTS;
            float x0 = (float) Math.cos(angle0) * CYLINDER_RADIUS;
            float z0 = (float) Math.sin(angle0) * CYLINDER_RADIUS;
            float x1 = (float) Math.cos(angle1) * CYLINDER_RADIUS;
            float z1 = (float) Math.sin(angle1) * CYLINDER_RADIUS;
            float u0 = (float) segment / CYLINDER_SEGMENTS;
            float u1 = (float) (segment + 1) / CYLINDER_SEGMENTS;

            builder.addVertex(x0, -CYLINDER_HALF_HEIGHT, z0).setUv(u0, 1);
            builder.addVertex(x1, -CYLINDER_HALF_HEIGHT, z1).setUv(u1, 1);
            builder.addVertex(x1, CYLINDER_HALF_HEIGHT, z1).setUv(u1, 0);
            builder.addVertex(x0, CYLINDER_HALF_HEIGHT, z0).setUv(u0, 0);
        }

        VertexBuffer buffer = new VertexBuffer(VertexBuffer.Usage.STATIC);
        buffer.bind();
        buffer.upload(builder.buildOrThrow());
        VertexBuffer.unbind();
        return buffer;
    }
}