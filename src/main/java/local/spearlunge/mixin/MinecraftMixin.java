package local.spearlunge.mixin;

import local.spearlunge.Macro;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow
    private boolean startAttack() {
        throw new AssertionError();
    }

    // Same point in the tick where vanilla handles hotbar keys and clicks
    @Inject(method = "handleKeybinds", at = @At("HEAD"))
    private void spearlunge$tick(CallbackInfo ci) {
        Macro.tick((Minecraft) (Object) this, this::startAttack);
    }
}
