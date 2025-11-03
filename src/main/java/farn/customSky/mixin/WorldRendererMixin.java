package farn.customSky.mixin;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import farn.customSky.CustomSky;
import net.minecraft.client.render.WorldRenderer;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WorldRenderer.class)
public class WorldRendererMixin {

    @Shadow
    private World world;

    @Shadow
    private TextureManager textureManager;

    @Inject(method = "renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getTime(F)F", shift = At.Shift.BEFORE, ordinal = 2))
    public void renderCustomSky(float par1, CallbackInfo ci) {
        float var6 = 1.0F - this.world.getRainGradient(par1);
        CustomSky.renderSky(this.world, this.textureManager, this.world.getTime(par1), var6);
    }

    @WrapWithCondition(
            method = "renderSky(F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glColor4f(FFFF)V", ordinal = 1)
    )
    public boolean stopStarWhenCustomSkyUnAllowed(float red, float green, float blue, float alpha) {
        return CustomSky.isCanHaveStars();
    }

    @WrapWithCondition(
            method = "renderSky(F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 1)
    )
    public boolean stopStarWhenCustomSkyUnAllowed(int list) {
        return CustomSky.isCanHaveStars();
    }

    @WrapWithCondition(
            method = "renderSky(F)V",
            at = {@At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 3
            ), @At(
                    value = "INVOKE",
                    target = "Lorg/lwjgl/opengl/GL11;glColor3f(FFF)V",
                    ordinal = 2
            )}
    )
    private boolean disableDarkSkyColor(float red, float green, float blue) {
        return !CustomSky.hasSkyLayers(this.world);
    }

    @WrapWithCondition(
            method = "renderSky(F)V",
            at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 2)
    )
    private boolean disableDarkSkyColor(int list) {
        return !CustomSky.hasSkyLayers(this.world);
    }
}
