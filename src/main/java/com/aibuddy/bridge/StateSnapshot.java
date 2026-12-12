package com.aibuddy.bridge;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

/** Oyunun o anki durumunu (can, konum, envanter, yakındaki varlıklar - modlular dahil) JSON'a çevirir. */
public final class StateSnapshot {
    private StateSnapshot() {}

    public static JsonObject build(Minecraft mc) {
        JsonObject o = new JsonObject();
        o.addProperty("t", "state");

        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) {
            o.addProperty("inGame", false);
            o.addProperty("screen", mc.screen == null ? "" : mc.screen.getClass().getSimpleName());
            return o;
        }

        o.addProperty("inGame", true);
        o.addProperty("self", p.getGameProfile().getName());
        o.addProperty("health", p.getHealth());
        o.addProperty("food", p.getFoodData().getFoodLevel());
        o.addProperty("x", p.getX());
        o.addProperty("y", p.getY());
        o.addProperty("z", p.getZ());
        o.addProperty("dimension", mc.level.dimension().location().toString());
        o.addProperty("dayTime", mc.level.getDayTime() % 24000L);
        o.addProperty("screen", mc.screen == null ? "" : mc.screen.getClass().getSimpleName());
        o.addProperty("selectedSlot", p.getInventory().selected);

        JsonArray inv = new JsonArray();
        for (int i = 0; i < p.getInventory().items.size(); i++) {
            ItemStack stack = p.getInventory().items.get(i);
            if (stack.isEmpty()) continue;
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            JsonObject it = new JsonObject();
            it.addProperty("id", key == null ? "unknown" : key.toString());
            it.addProperty("count", stack.getCount());
            it.addProperty("slot", i);
            it.addProperty("edible", stack.isEdible());
            inv.add(it);
        }
        o.add("inventory", inv);

        JsonArray ents = new JsonArray();
        int count = 0;
        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == p) continue;
            float dist = p.distanceTo(e);
            if (dist > 24.0f) continue;
            if (count++ >= 40) break;

            ResourceLocation key = ForgeRegistries.ENTITY_TYPES.getKey(e.getType());
            JsonObject eo = new JsonObject();
            eo.addProperty("id", key == null ? "unknown" : key.toString());
            eo.addProperty("name", e.getName().getString());
            eo.addProperty("dist", Math.round(dist * 10.0f) / 10.0f);
            eo.addProperty("x", e.getX());
            eo.addProperty("y", e.getY());
            eo.addProperty("z", e.getZ());
            eo.addProperty("hostile", e instanceof Enemy);
            eo.addProperty("player", e instanceof Player);
            ents.add(eo);
        }
        o.add("entities", ents);
        return o;
    }
}
