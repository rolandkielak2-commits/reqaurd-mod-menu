package pl.requard.menu.mixin;

import net.minecraft.client.render.Camera;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import pl.requard.menu.Requard;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void requard$zoom(Camera camera, float tickDelta, boolean changingFov, CallbackInfoReturnable<Double> info) {
        if (Requard.zooming()) info.setReturnValue(info.getReturnValue() / 4);
    }
}
