package dev.worldw1.keypulse.mixin;

import dev.worldw1.keypulse.KeyPulse;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.world.item.*;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

@Mixin(MouseHandler.class)
public class Hook {
  @Inject(method = "onButton", at = @At("HEAD"))
  private void click(
      long w, net.minecraft.client.input.MouseButtonInfo info, int action, CallbackInfo ci) {
    if (action != 1 || Minecraft.getInstance().screen != null || info.button() > 1) return;
    var queue = info.button() == 0 ? KeyPulse.left : KeyPulse.right;
    if (queue.size() >= 256) queue.removeFirst();
    queue.addLast(System.nanoTime());
  }
}
