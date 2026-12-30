package nova.mixin;

import net.minecraft.client.render.GameRenderer;
import nova.Nova;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
    @Inject(method = "getBasicProjectionMatrix", at = @At("RETURN"), require = 0)
    private void nova$aspect(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (Nova.ON.getOrDefault("Aspect Ratio", false)) cir.getReturnValue().scaleLocal(Nova.STRETCH, 1f, 1f);
    }
}
