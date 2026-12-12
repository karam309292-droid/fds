package com.aibuddy.bridge;

import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.DeathScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

/** Uygulamadan gelen komutları oyun iş parçacığında çalıştırır ve sonucu geri bildirir. */
public final class Commands {
    private Commands() {}

    public static JsonObject run(Minecraft mc, JsonObject c) {
        String msg;
        boolean ok = true;
        try {
            msg = exec(mc, str(c, "cmd"), c);
        } catch (Throwable t) {
            ok = false;
            msg = t.toString();
        }
        JsonObject r = new JsonObject();
        r.addProperty("t", "result");
        if (c.has("id")) r.add("id", c.get("id"));
        r.addProperty("ok", ok);
        r.addProperty("msg", msg);
        return r;
    }

    private static String exec(Minecraft mc, String cmd, JsonObject c) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) return "Henüz bir dünyada değilim.";

        switch (cmd) {
            case "chat": {
                p.connection.sendChat(str(c, "text"));
                return "Yazıldı.";
            }
            case "goto": {
                double x = c.get("x").getAsDouble(), y = c.get("y").getAsDouble(), z = c.get("z").getAsDouble();
                Steering.stopAll(mc);
                String b = String.format(Locale.ROOT, "goto %d %d %d", (int) Math.floor(x), (int) Math.floor(y), (int) Math.floor(z));
                if (BaritoneBridge.exec(b)) return "Yol bulucu ile gidiyorum.";
                Steering.goTo(new Vec3(x, y, z));
                return "Basit yürüyüşle gidiyorum (Baritone yok).";
            }
            case "follow": {
                String name = str(c, "name");
                Steering.stopAll(mc);
                if (BaritoneBridge.exec("follow player " + name)) return "Yol bulucu ile takip ediyorum.";
                Steering.follow(name);
                return "Basit yürüyüşle takip ediyorum (Baritone yok).";
            }
            case "stop": {
                BaritoneBridge.exec("cancel");
                Steering.stopAll(mc);
                return "Durdum.";
            }
            case "mine": {
                String block = str(c, "block");
                Steering.stopAll(mc);
                if (BaritoneBridge.exec("mine " + block)) return block + " aranıyor ve kırılıyor.";
                return "Madencilik için Baritone modu gerekli.";
            }
            case "attack": {
                String needle = str(c, "name").toLowerCase(Locale.ROOT);
                Entity best = null;
                float bestDist = 16.0f;
                for (Entity e : mc.level.entitiesForRendering()) {
                    if (e == p || !e.isAlive()) continue;
                    ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
                    String label = ((key == null ? "" : key.toString()) + " " + e.getName().getString()).toLowerCase(Locale.ROOT);
                    if (!label.contains(needle)) continue;
                    float d = p.distanceTo(e);
                    if (d < bestDist) { best = e; bestDist = d; }
                }
                if (best == null) return "Yakında '" + needle + "' bulamadım.";
                BaritoneBridge.exec("cancel");
                Steering.attack(best);
                return "Saldırıyorum.";
            }
            case "equip": {
                String item = str(c, "item");
                for (int i = 0; i < 9; i++) {
                    ItemStack s = p.getInventory().items.get(i);
                    if (s.isEmpty()) continue;
                    ResourceLocation key = ForgeRegistries.ITEMS.getKey(s.getItem());
                    if (key != null && key.toString().equals(item)) {
                        p.getInventory().selected = i;
                        return "Eşya ele alındı.";
                    }
                }
                return "Hotbar'da '" + item + "' yok.";
            }
            case "use": {
                Steering.holdUse(c.has("ticks") ? c.get("ticks").getAsInt() : 32);
                return "Eşya kullanılıyor.";
            }
            case "respawn": {
                if (mc.screen instanceof DeathScreen) {
                    p.respawn();
                    return "Yeniden doğuyorum.";
                }
                return "Ölü değilim.";
            }
            default:
                return "Bilinmeyen komut: " + cmd;
        }
    }

    private static String str(JsonObject o, String k) {
        return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : "";
    }
}
