package com.github.techno3d.mountflutes.particles;

import javax.annotation.Nullable;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

public class SpawningParticleProvider implements ParticleProvider<SimpleParticleType> {
    private final SpriteSet spriteSet;

    public SpawningParticleProvider(SpriteSet spriteSet) {
        this.spriteSet = spriteSet;
    }

    @Override
    @Nullable
    public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
            double xSpeed, double ySpeed, double zSpeed) {
        return new SpawningParticle(level, x, y, z, spriteSet, xSpeed, ySpeed, zSpeed);
    }
    
}
