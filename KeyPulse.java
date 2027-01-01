package dev.worldw1.keypulse;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.*;
import net.minecraft.client.gui.*;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.*;

public final class KeyPulse implements ClientModInitializer {
  private static final Config C =
      new Config("showCps", "1", "fadeMs", "240", "x", "8", "y", "122", "color", "0x89EBDA");

  public static int num(String key, int fallback) {
    return switch (key) {
      case "showCps" -> C.number(key, fallback, 0, 1);
      case "fadeMs" -> C.number(key, fallback, 1, 5000);
      case "x" -> C.number(key, fallback, 0, 16384);
      case "y" -> C.number(key, fallback, 0, 16384);
      case "color" -> C.number(key, fallback, 0, 16777215);
      default -> fallback;
    };
  }

  long[] pressed = new long[5];
  public static final java.util.Deque<Long> left = new java.util.ArrayDeque<>(),
      right = new java.util.ArrayDeque<>();

  public void onInitializeClient() {
    HudElementRegistry.addLast(
        Identifier.fromNamespaceAndPath("keypulse", "hud"),
        (g, time) -> {
          var mc = Minecraft.getInstance();
          var p = mc.player;
          if (p == null || mc.screen != null || mc.options.hideGui || p.isSpectator()) return;
          int x = num("x", 8), y = num("y", 8), color = 0xff000000 | num("color", 0x89EBDA);
          String label = "";
          var o = mc.options;
          KeyMapping[] keys = {o.keyUp, o.keyLeft, o.keyDown, o.keyRight, o.keyJump};
          String[] names = {"W", "A", "S", "D", "Space"};
          long now = System.nanoTime();
          int start = x;
          for (int j = 0; j < 5; j++) {
            if (keys[j].isDown()) pressed[j] = now;
            int a =
                (int)
                    Math.clamp(
                        255 - (now - pressed[j]) / 1e6 * 200 / Math.max(1, num("fadeMs", 240)),
                        55,
                        255);
            g.drawString(mc.font, names[j], x, y + 2, (color & 0xffffff) | (a << 24), true);
            x += j == 4 ? 36 : 12;
          }
          left.removeIf(v -> now - v > 1000000000L);
          right.removeIf(v -> now - v > 1000000000L);
          if(num("showCps",1)==1)label = "L " + left.size() + "  R " + right.size() + " CPS";
          if (!label.isEmpty()) {
            g.fill(x, y, x + mc.font.width(label) + 8, y + 12, 0xb0101724);
            g.drawString(mc.font, label, x + 4, y + 2, color, true);
          }
        });
  }
}
