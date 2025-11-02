package farn.customSky.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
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

    @Shadow private World world;

    @Shadow private TextureManager textureManager;

    @Inject(method="renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;getTime(F)F", shift = At.Shift.BEFORE, ordinal = 2))
    public void renderCustomSky(float par1, CallbackInfo ci) {
        float var6 = 1.0F - this.world.getRainGradient(par1);
        CustomSky.renderSky(this.world, this.textureManager, this.world.getTime(par1), var6);
    }

    @ModifyExpressionValue(method="renderSky", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/World;calculateSkyLightIntensity(F)F"))
    public float returnNegativeWhenHasCustomSky(float original) {
        return CustomSky.hasSkyLayers(this.world) ? -1.0F : original;
    }
}
