package com.lightning.northstar.planet.data.render;

import com.lightning.northstar.Northstar;
import com.lightning.northstar.planet.Planet;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.serialization.MapCodec;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.joml.Vector4fc;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class SystemPlanetRenderer implements PlanetSpriteRenderer {

    public static final SystemPlanetRenderer INSTANCE = new SystemPlanetRenderer();
    public static final ResourceLocation TYPE = Northstar.asResource("system");
    public static final MapCodec<SystemPlanetRenderer> CODEC = MapCodec.unit(INSTANCE);

    private SystemPlanetRenderer() {
    }

    @Override
    public ResourceLocation type() {
        return TYPE;
    }

    @Override
    public void render(Level level, PoseStack pose, VertexConsumer vc, float size, Vector4fc color, Planet planet) {
        ResourceLocation star = planet.system.root().key.location();
        ResourceLocation body = planet.key.location();
        ResourceLocation texture = Northstar.asResource(star.getPath() + "/" + body.getPath());
        PlanetSpriteRenderer.simple(texture).render(level, pose, vc, size, color, planet);
    }
}