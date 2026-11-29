package com.lightning.northstar.planet.data.orbit;

import com.lightning.northstar.Northstar;
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.resources.ResourceLocation;
import org.joml.Vector3d;

import javax.annotation.ParametersAreNonnullByDefault;

/** Places a stationary star system relative to Sol using light-years and spherical angles. */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public record InterstellarOrbitProvider(double distanceFromSolLightYears, double longitudeDegrees, double latitudeDegrees) implements OrbitProvider {

    private static final double ASTRONOMICAL_UNITS_PER_LIGHT_YEAR = 63241.07708426628;

    public static final ResourceLocation TYPE = Northstar.asResource("interstellar");
    public static final MapCodec<InterstellarOrbitProvider> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
            Codec.doubleRange(0, Double.MAX_VALUE).fieldOf("distance_from_sol_ly").forGetter(InterstellarOrbitProvider::distanceFromSolLightYears),
            Codec.DOUBLE.optionalFieldOf("longitude_deg", 0.0).forGetter(InterstellarOrbitProvider::longitudeDegrees),
            Codec.doubleRange(-90, 90).optionalFieldOf("latitude_deg", 0.0).forGetter(InterstellarOrbitProvider::latitudeDegrees)
    ).apply(i, InterstellarOrbitProvider::new));

    @Override
    public ResourceLocation type() {
        return TYPE;
    }

    @Override
    public double approximateRadius() {
        return distanceFromSolLightYears * ASTRONOMICAL_UNITS_PER_LIGHT_YEAR;
    }

    @Override
    public double getVisualAngle(double deltaDays) {
        return 0;
    }

    @Override
    public Vector3d getRotationAxis(Vector3d dest) {
        return dest.set(0, 1, 0);
    }

    @Override
    public Vector3d calculatePosition(double deltaDays, Vector3d dest) {
        double longitude = Math.toRadians(longitudeDegrees);
        double latitude = Math.toRadians(latitudeDegrees);
        double horizontalDistance = approximateRadius() * Math.cos(latitude);
        return dest.set(
                horizontalDistance * Math.cos(longitude),
                approximateRadius() * Math.sin(latitude),
                horizontalDistance * Math.sin(longitude)
        );
    }
}