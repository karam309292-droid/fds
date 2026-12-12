package com.aibuddy.bridge;

import java.lang.reflect.Method;

/**
 * Baritone yüklüyse (yol bulma, madencilik) komutlarını yansıma (reflection) ile çağırır.
 * Baritone yoksa hiçbir şey olmaz; derleme sırasında Baritone gerekmez.
 */
public final class BaritoneBridge {
    private BaritoneBridge() {}

    public static boolean isPresent() {
        try {
            Class.forName("baritone.api.BaritoneAPI");
            return true;
        } catch (Throwable t) {
            return false;
        }
    }

    /** "goto 10 64 10", "mine diamond_ore", "cancel" gibi Baritone komutunu çalıştırır. */
    public static boolean exec(String command) {
        try {
            Class<?> api = Class.forName("baritone.api.BaritoneAPI");
            Object provider = api.getMethod("getProvider").invoke(null);

            Class<?> providerIface = Class.forName("baritone.api.IBaritoneProvider");
            Object baritone = providerIface.getMethod("getPrimaryBaritone").invoke(provider);

            Class<?> baritoneIface = Class.forName("baritone.api.IBaritone");
            Object manager = baritoneIface.getMethod("getCommandManager").invoke(baritone);

            Class<?> managerIface = Class.forName("baritone.api.command.manager.ICommandManager");
            Method execute = managerIface.getMethod("execute", String.class);
            execute.invoke(manager, command);
            return true;
        } catch (Throwable t) {
            return false;
        }
    }
}
