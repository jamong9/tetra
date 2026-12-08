package se.mickelus.tetra.mixin.compat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.neoforged.fml.ModList;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import se.mickelus.tetra.items.modular.impl.ModularDoubleHeadedItem;

@Mixin(ItemStack.class)
public abstract class HoldMyItemsUseAnimationMixin {
    @Unique
    private static final StackWalker tetra$animationCaller = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE);

    @Inject(method = "getUseAnimation", at = @At("RETURN"), cancellable = true)
    private void tetra$useToolPoseWhileIdle(CallbackInfoReturnable<UseAnim> callback) {
        ItemStack stack = (ItemStack) (Object) this;
        if (callback.getReturnValue() == UseAnim.SPEAR
                && stack.getItem() instanceof ModularDoubleHeadedItem item
                && ModList.get().isLoaded("holdmyitemsnf")
                && item.getChargeableAbility(stack) != null
                // Mixin does not resolve wildcard injection selectors against another mixin's merged handler.
                && tetra$animationCaller.walk(frames -> frames.dropWhile(frame -> frame.getDeclaringClass() == ItemStack.class)
                        .findFirst()
                        .filter(frame -> frame.getDeclaringClass() == ItemInHandRenderer.class)
                        .map(StackWalker.StackFrame::getMethodName)
                        .filter(name -> name.startsWith("handler$") && name.endsWith("$onRenderArmWithItem"))
                        .isPresent())) {
            var player = Minecraft.getInstance().player;
            if (player != null && !(player.isUsingItem() && player.getUseItem() == stack)) {
                callback.setReturnValue(UseAnim.NONE);
            }
        }
    }
}
