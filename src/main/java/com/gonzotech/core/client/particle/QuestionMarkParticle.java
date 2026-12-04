package com.gonzotech.core.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

/** Independent question sprite. Never a HeartParticle, including at expiry. */
public final class QuestionMarkParticle extends TextureSheetParticle {
    private QuestionMarkParticle(ClientLevel level,double x,double y,double z,SpriteSet sprites) {
        super(level,x,y+.5,z,0,0,0);
        speedUpWhenYMotionIsBlocked=true;friction=.86F;
        xd*=.01;yd=yd*.01+.1;zd*=.01;
        quadSize*=1.5F;lifetime=16;hasPhysics=false;
        setColor(1,1,1);pickSprite(sprites);
    }
    @Override public ParticleRenderType getRenderType() {return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;}
    @Override public float getQuadSize(float partialTick) {
        return quadSize*Mth.clamp((age+partialTick)/lifetime*32,0,1);
    }
    @Override public void tick() {
        super.tick();
        alpha=Mth.clamp((lifetime-age)/8F,0,1);
    }
    public static final class Provider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;
        public Provider(SpriteSet sprites) {this.sprites=sprites;}
        @Override public Particle createParticle(SimpleParticleType type,ClientLevel level,double x,double y,double z,double dx,double dy,double dz) {
            return new QuestionMarkParticle(level,x,y,z,sprites);
        }
    }
}
