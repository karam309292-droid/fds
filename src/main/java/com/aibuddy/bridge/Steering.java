package com.aibuddy.bridge;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/**
 * Baritone yokken kullanılan çok basit yürüme/takip/saldırı kontrolü.
 * Düz arazide iş görür; engelleri aşmak için Baritone önerilir.
 */
public final class Steering {
    private static Vec3 goal;
    private static String followName;
    private static Entity attackTarget;
    private static int useTicks;
    private static boolean driving;

    private Steering() {}

    public static void goTo(Vec3 v) { clear(); goal = v; }
    public static void follow(String name) { clear(); followName = name; }
    public static void attack(Entity e) { clear(); attackTarget = e; }
    public static void holdUse(int ticks) { useTicks = Math.max(0, ticks); }
    public static void clear() { goal = null; followName = null; attackTarget = null; }

    public static void stopAll(Minecraft mc) {
        clear();
        useTicks = 0;
        release(mc);
    }

    private static void release(Minecraft mc) {
        mc.options.keyUp.setDown(false);
        mc.options.keyJump.setDown(false);
        mc.options.keyUse.setDown(false);
        driving = false;
    }

    public static void tick(Minecraft mc) {
        LocalPlayer p = mc.player;
        if (p == null || mc.level == null) { driving = false; return; }

        boolean active = false;

        if (useTicks > 0) {
            mc.options.keyUse.setDown(true);
            useTicks--;
            active = true;
            if (useTicks == 0) mc.options.keyUse.setDown(false);
        }

        Vec3 target = null;
        double stopDist = 1.5;

        if (attackTarget != null) {
            if (!attackTarget.isAlive() || attackTarget.isRemoved()) {
                attackTarget = null;
            } else {
                target = attackTarget.position();
                stopDist = 2.0;
                if (p.distanceTo(attackTarget) < 3.2f && p.getAttackStrengthScale(0.0f) >= 0.9f) {
                    mc.gameMode.attack(p, attackTarget);
                    p.swing(InteractionHand.MAIN_HAND);
                }
            }
        } else if (followName != null) {
            for (Player other : mc.level.players()) {
                if (other != p && other.getGameProfile().getName().equalsIgnoreCase(followName)) {
                    target = other.position();
                    stopDist = 3.0;
                    break;
                }
            }
        } else if (goal != null) {
            target = goal;
        }

        if (target != null) {
            double dx = target.x - p.getX();
            double dz = target.z - p.getZ();
            double dist = Math.sqrt(dx * dx + dz * dz);
            if (dist > stopDist) {
                p.setYRot((float) Math.toDegrees(Math.atan2(-dx, dz)));
                p.setXRot(0.0f);
                mc.options.keyUp.setDown(true);
                mc.options.keyJump.setDown(p.horizontalCollision);
                active = true;
                driving = true;
            } else if (goal != null && attackTarget == null && followName == null) {
                goal = null; // vardık
            }
        }

        if (!active && driving) {
            mc.options.keyUp.setDown(false);
            mc.options.keyJump.setDown(false);
            driving = false;
        }
    }
}
